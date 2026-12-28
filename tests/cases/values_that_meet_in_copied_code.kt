// FILE: lib/Lib.kt
package lib

enum class St { A, B }
enum class Un { X, Y }

// Variables that get values of several classes
inline fun numbersVar(crossinline c: () -> Boolean): () -> Number = { var n: Number = 1; if (c()) n = 2L; n }
inline fun plain(c: Boolean): Int { var n: Number = 1; if (c) n = 2L; return n.toInt() }
inline fun loop(a: Int): Int { var n: Number = a; while (n.toInt() < 3) { n = n.toLong() + 1 }; return n.toInt() }
inline fun destruct(b: Boolean): Int { var (p, q) = Pair<Number, Number>(1, 2L); if (b) p = 5L; q = 3; return p.toInt() + q.toInt() }
inline fun whenVar(i: Int): Int { val n: Number; when (i) { 1 -> n = 1; 2 -> n = 2L; else -> n = 3.0 }; return n.toInt() }
inline fun tryVar(s: String): Int { var n: Number = 0L; try { n = s.toInt() } catch (_: Exception) { n = 7.5f }; return n.toInt() }
inline fun forVar(l: List<Int>): Int { var best: Number? = null; for (x in l) { if (best == null || x > best.toInt()) best = x; else best = best.toLong() }; return best!!.toInt() }
inline fun given(b: Boolean, f: (Number) -> Unit) { var n: Number = 1; if (b) n = 2L; f(n) }

// Values that `val`s, parameters and receivers hold
inline fun valIf(b: Boolean): Int { val x: Number = 1; val y: Number = 2L; return (if (b) x else y).toInt() }
@PublishedApi internal inline fun choose(b: Boolean, x: Number, y: Number): Number = if (b) x else y
inline fun viaChoose(b: Boolean): Int = choose(b, 1, 2L).toInt()
inline fun viaNamed(b: Boolean): Int = choose(y = 2L, b = b, x = 1).toInt()
inline fun early(a: Int?): Number { val x: Number = a ?: return 4L; return x }
inline fun dfl(b: Boolean, x: Number = 1, y: Number = 2L): Number = if (b) x else y
inline fun viaDfl(b: Boolean): Int = dfl(b).toInt() + dfl(b, y = 7).toInt()
inline fun later(b: Boolean): Number { val x: Number = 1; if (b) return x; return 2L }
inline fun again(b: Boolean): Int { val x: Number = 1; val y: Number = 2L; var v: Number = x; if (b) v = y; return v.toInt() }
inline fun forms(i: Int): String { val x: Number = 1; val y: Number = 2L; val z: Number? = if (i == 0) 3.5 else null
  val a = when (i) { 0 -> x; 1 -> y; else -> z ?: x }; val b = try { if (i == 0) x else error("") } catch (_: Exception) { y }; val c = z ?: y
  return "${a.toInt()} ${b.toInt()} ${c.toInt()}" }
inline fun arrs(b: Boolean): Int { val x: Array<out Number> = arrayOf(1); val y: Array<out Number> = arrayOf(2L, 3L); return (if (b) x else y).size }
inline fun inLam(crossinline c: () -> Boolean): () -> Number = { val x: Number = 1; val y: Number = 2L; if (c()) x else y }
inline fun loopVal(l: List<Int>): Int { var best: Number = 9L; for (n in l) { val m: Number = n; if (m.toInt() < best.toInt()) best = m }; return best.toInt() }
@PublishedApi internal inline fun Number.orElse(b: Boolean, o: Number): Number = if (b) this else o
inline fun viaRecv(b: Boolean): Int = 1.orElse(b, 2L).toInt()
@PublishedApi internal inline fun two(f: (Number, Number) -> Number): Number = f(1, 2L)
inline fun viaTwo(b: Boolean): Int = two { p, q -> if (b) p else q }.toInt()
inline fun whenSubj(b: Boolean): Int = when (val s: Number = 1) { 5 -> 0; else -> (if (b) s else 2L).toInt() }
class Ctx(val n: Number)
inline fun destr(b: Boolean): Int { val (p, q) = Pair<Number, Number>(1, 2L); return (if (b) p else q).toInt() }

// Values of a type parameter that are cast to what they meet as
inline fun <reified T : Enum<T>> upIf(b: Boolean, d: Enum<*>): Enum<*> = if (b) enumValueOf<T>("B") as Enum<*> else d
inline fun <reified T : Enum<T>> upTry(d: Enum<*>): (String) -> Enum<*> = { try { enumValueOf<T>(it) as Enum<*> } catch (_: IllegalArgumentException) { d } }
inline fun <reified T : Enum<T>> upReturn(b: Boolean, d: Enum<*>): Enum<*> { if (b) return enumValueOf<T>("B") as Enum<*>; return d }
inline fun <reified T : Enum<T>> upVal(b: Boolean, d: Enum<*>): Enum<*> { val e: Enum<*> = enumValueOf<T>("B") as Enum<*>; return if (b) e else d }
inline fun <reified T : Enum<T>> upVar(b: Boolean, d: Enum<*>): Enum<*> { var y: Enum<*> = d; if (b) y = enumValueOf<T>("B") as Enum<*>; return y }
@PublishedApi internal inline fun Enum<*>.unless(b: Boolean, o: Enum<*>): Enum<*> = if (b) this else o
inline fun <reified T : Enum<T>> upRecv(b: Boolean, d: Enum<*>): Enum<*> = (enumValueOf<T>("B") as Enum<*>).unless(b, d)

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
    fun valIf(): Any? = valIf(z)
    fun viaChoose(): Any? = viaChoose(z)
    fun viaNamed(): Any? = viaNamed(z)
    fun early(): Any? = early(if (z) 1 else null).toInt()
    fun dfl(): Any? = dfl(z).toInt()
    fun viaDfl(): Any? = viaDfl(z)
    fun later(): Any? = later(z).toInt()
    fun again(): Any? = again(z)
    fun arrs(): Any? = arrs(z)
    fun inLam(): Any? = inLam { z }()
    fun loopVal(): Any? = loopVal(if (z) listOf(3, 2) else listOf(11))
    fun viaRecv(): Any? = viaRecv(z)
    fun viaTwo(): Any? = viaTwo(z)
    fun whenSubj(): Any? = whenSubj(z)
    fun destr(): Any? = destr(z)
    fun upIf(): Any? = upIf<St>(z, Un.X).name
    fun upTry(): Any? = upTry<St>(Un.X)(if (z) "B" else "q").name
    fun upReturn(): Any? = upReturn<St>(z, Un.X).name
    fun upVal(): Any? = upVal<St>(z, Un.X).name
    fun upVar(): Any? = upVar<St>(z, Un.X).name
    fun upRecv(): Any? = upRecv<St>(z, Un.X).name
    fun forms(): Any? = forms(if (z) 0 else 1) + forms(2)
}

fun main() {
    for (z in listOf(true, false)) {
        with(Caller(z)) {
            println(listOf(numbersVar(), plain(), numbersCall(), numbersReturn(), numbersRun(), numbersLast()))
            println(listOf(loop(), source(), viaHidden(), pick(), pickT(), pickTry()))
            println(listOf(stateOr(), num(), getter(), genUse(), gen(), destruct()))
            println(listOf(whenVar(), tryVar(), forVar(), given()))
            println(listOf(valIf(), viaChoose(), viaNamed(), early(), dfl(), viaDfl()))
            println(listOf(later(), again(), arrs(), inLam(), loopVal(), viaRecv()))
            println(listOf(viaTwo(), whenSubj(), destr(), forms()))
            println(listOf(upIf(), upTry(), upReturn(), upVal(), upVar(), upRecv()))
        }
    }
}
