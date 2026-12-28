// FILE: lib/Lib.kt
package lib

enum class St { A, B }

// Variables that get values of several classes
inline fun numbersVar(crossinline c: () -> Boolean): () -> Number = { var n: Number = 1; if (c()) n = 2L; n }
inline fun plain(c: Boolean): Int { var n: Number = 1; if (c) n = 2L; return n.toInt() }
inline fun loop(a: Int): Int { var n: Number = a; while (n.toInt() < 3) { n = n.toLong() + 1 }; return n.toInt() }
inline fun destruct(b: Boolean): Int { var (p, q) = Pair<Number, Number>(1, 2L); if (b) p = 5L; q = 3; return p.toInt() + q.toInt() }
inline fun whenVar(i: Int): Int { val n: Number; when (i) { 1 -> n = 1; 2 -> n = 2L; else -> n = 3.0 }; return n.toInt() }
inline fun tryVar(s: String): Int { var n: Number = 0L; try { n = s.toInt() } catch (_: Exception) { n = 7.5f }; return n.toInt() }
inline fun forVar(l: List<Int>): Int { var best: Number? = null; for (x in l) { if (best == null || x > best.toInt()) best = x; else best = best.toLong() }; return best!!.toInt() }
inline fun given(b: Boolean, f: (Number) -> Unit) { var n: Number = 1; if (b) n = 2L; f(n) }

// Several returns
@PublishedApi internal inline fun hidden(b: Boolean): Number { if (b) return 1; return 2L }
inline fun viaHidden(b: Boolean): Int = hidden(b).toInt()
inline fun pick(b: Boolean): Number { if (b) return 1; return 2L }
inline fun <reified T> pickT(b: Boolean): Number { if (b) return 1; return 2L }
inline fun pickTry(b: Boolean): Number { try { if (b) return 1; return 2L } finally { println("f") } }
inline fun <reified T : Enum<T>> stateOr(s: String, d: T): T { if (s != "") return enumValueOf<T>(s); return d }
inline val Boolean.num: Number get() { if (this) return 1; return 2L }
inline fun getter(crossinline c: () -> Boolean): () -> Number = { c().num }
inline fun <T> gen(b: Boolean, x: T, y: T): T { var z = x; if (b) z = y; return z }
inline fun genUse(b: Boolean): Int = gen<Number>(b, 1, 2L).toInt()

// Returns from inlined lambdas, and copies of the functions above
inline fun numbersCall(crossinline c: () -> Boolean): () -> Number = { pick(c()) }
inline fun h(f: () -> Number): Number = f()
inline fun numbersReturn(crossinline c: () -> Boolean): () -> Number = { h { if (c()) return@h 1; 2L } }
inline fun numbersRun(crossinline c: () -> Boolean): () -> Number = { run<Number> { if (c()) return@run 1; 2L } }
inline fun numbersLast(crossinline c: () -> Boolean): () -> Number = { h { if (c()) return@h 1; return@h 2L } }
abstract class Source { abstract fun next(): Number }
inline fun source(crossinline c: () -> Boolean): Source = object : Source() { override fun next(): Number { var n: Number = 1; if (c()) n = 2L; return pick(n.toInt() == 1).toInt() + n.toInt() } }
// FILE: Main.kt
import lib.*

class Caller(val z: Boolean) {
    fun numbersVar(): Any? = numbersVar { z }()
    fun plain(): Any? = plain(z)
    fun numbersCall(): Any? = numbersCall { z }()
    fun numbersReturn(): Any? = numbersReturn { z }()
    fun numbersRun(): Any? = numbersRun { z }()
    fun numbersLast(): Any? = numbersLast { z }()
    fun loop(): Any? = loop(if (z) 1 else 5)
    fun source(): Any? = source { z }.next()
    fun viaHidden(): Any? = viaHidden(z)
    fun pick(): Any? = pick(z).toInt()
    fun pickT(): Any? = pickT<Int>(z).toInt()
    fun pickTry(): Any? = pickTry(z).toInt()
    fun stateOr(): Any? = stateOr<St>(if (z) "B" else "", St.A).name
    fun num(): Any? = z.num.toInt()
    fun getter(): Any? = getter { z }()
    fun genUse(): Any? = genUse(z)
    fun gen(): Any? = gen<Number>(z, 1, 2L).toInt()
    fun destruct(): Any? = destruct(z)
    fun whenVar(): Any? = whenVar(if (z) 1 else 2) + whenVar(3)
    fun tryVar(): Any? = tryVar(if (z) "1" else "q")
    fun forVar(): Any? = forVar(if (z) listOf(1, 3, 2) else listOf(4))
    fun given(): Any? = run { var s = ""; given(z) { s += it }; s }
}

fun main() {
    for (z in listOf(true, false)) {
        with(Caller(z)) {
            println(listOf(numbersVar(), plain(), numbersCall(), numbersReturn(), numbersRun(), numbersLast()))
            println(listOf(loop(), source(), viaHidden(), pick(), pickT(), pickTry()))
            println(listOf(stateOr(), num(), getter(), genUse(), gen(), destruct()))
            println(listOf(whenVar(), tryVar(), forVar(), given()))
        }
    }
}
