// A Boolean val that says a captured var isn't null narrows the var in the lambda that assigns it.
class S(val n: Int)
fun interface Sink { fun emit(x: Int) }
fun each(l: List<Int>, block: Sink) { for (x in l) block.emit(x) }
fun twice(f: (Int) -> Unit) { f(1); f(2) }
fun assigned() { var s: S? = null; twice { val same = s != null; if (!same) s = S(it); println(s.n) } }
fun last() {
    var s: S? = null; var last = 0
    each(listOf(1, 1, 2)) { c ->
        val same = s != null && c == last && c > 0
        if (!same) { s?.let { println("end ${it.n}") }; s = S(c); last = c }
        println(s.n)
    }
    s?.let { println(it.n) }
}
fun none() { var s: S? = null; twice { val none = s == null; if (none) { s = S(it) }; println(s.n) } }
fun type() { var a: Any = 1; twice { val text = a is String; if (!text) a = "t$it"; println(a.length) } }
fun main() { assigned(); last(); none(); type() }
