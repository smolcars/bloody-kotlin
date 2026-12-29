import kotlin.reflect.KProperty
fun <T> count(f: () -> T): Int { f(); return 1 }
fun <T> later(f: () -> T): T = f()
fun <T> given(x: T): T = x
interface Shape { fun area(k: Int): Int }
class Box(var v: Int) {
    val own = later { count { { x: Int -> this.v + x } } }
    fun m() = later { later { { x: Int -> this@Box.v + v + x } } }(1)
    inner class In { fun k() = later { count { { x: Int -> this@Box.v + x } } } }
}
class D { operator fun getValue(t: Any?, p: KProperty<*>) = p.name }
fun loops(): Int {
    var sum = 0
    val f = later { later { { n: Int -> for (i in 1..n) { if (i == 2) continue; if (i > 4) break; sum += i }; while (true) { sum++; if (sum > 5) break }; sum } } }
    f(5)
    count { { n: Int -> outer@ for (i in 1..n) for (j in 1..n) { if (j == 2) continue@outer; if (i == 3) break@outer; sum += j } } }
    return sum
}
fun objects(): Int {
    val f = later { later { { n: Int -> object : Shape { override fun area(k: Int): Int { val l = listOf(1, 2).map { it + k + n }; return l.sum() } } } } }
    val g = later { count { { n: Int -> class L(val z: Int) { fun q() = z + n }; L(2).q() } } }
    return f(1).area(2) + g
}
fun locals(): String {
    val f = later { later { { n: Int -> fun up(k: Int): Int { if (k == 0) return n; return up(k - 1) + 1 }; val d by D(); d + up(3) } } }
    return f(2)
}
fun tries(): String {
    val f = later { later { t@{ s: String -> try { if (s == "") return@t -1; s.toInt() } catch (e: NumberFormatException) { return@t 7 } finally { print("[f]") } } } }
    return "${f("5")} ${f("x")} ${f("")}"
}
fun whens(o: Any?): Any? {
    val f = later { later { { x: Any? -> when (x) { is String -> x.length; null -> "null"; in listOf(1, 2) -> "small"; else -> x } } } }
    return listOf(f(o), f(null), f(1), f(9.0))
}
fun smart(s: String?): Int {
    if (s == null) return -1
    val f = later { later { { x: Int -> s.length + x } } }
    val g = later { count { { x: Int? -> if (x == null) 0 else x + s.length } } }
    return f(1) + g
}
fun String.ext() = later { later { { x: Int -> this.length + length + x } } }(1)
fun captured(): Int { var c = 0; val f = later { later { { x: Int -> c += x; later { later { { y: Int -> c += y } } }(2); c } } }; f(1); return f(1) }
fun <E : Comparable<E>> gen(a: E, b: E) = later { later { { x: E -> if (x > a) b else a } } }(b)
fun destruct() = later { later { { (a, b): Pair<Int, String> -> b.repeat(a) } } }(3 to "z")
fun inl(): Int = later { later { { x: Int -> run { if (x > 1) { listOf(1).forEach { if (it == 1) return@forEach }; x } else 2 } } } }(3)
fun main() {
    val b = Box(4)
    println("${b.own} ${b.m()} ${b.In().k()}")
    println(loops()); println(objects()); println(locals()); println(tries()); println(whens("abc")); println(smart("xy"))
    println("ab".ext()); println(captured()); println(gen(1, 2)); println(destruct()); println(inl())
}
