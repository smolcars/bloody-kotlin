// CASE: loops over properties that may change
class R {
    var s: Array<String?>? = arrayOf("a", null)
    var l: List<String>? = listOf("b", "c")
    val v: Iterable<Int>? get() = listOf(1, 2)
    var m: Map<String, Int>? = mapOf("d" to 3, "e" to 4)
    var c: String? = "fg"
    var i: IntArray? = intArrayOf(5, 6)
    var r: IntRange? = 7..9
    var p: IntProgression? = 9 downTo 1 step 4
    var u: UIntRange? = 1u..3u
    var it: Iterator<Int>? = null
    fun own(): String { if (l == null) return ""; var t = ""; for (x in l) t += x; for (x in this.l) t += x.length; return t }
}
fun arrays(r: R): String { if (r.s == null || r.i == null) return ""; var t = ""; for (x in r.s) t += x; for (x in r.i) t += x + 1; return t }
fun lists(r: R): String { if (r.l == null) return ""; var t = ""; for (x in r.l) t += x.length; for (x: CharSequence in r.l) t += x; return t }
fun getters(r: R): Int { if (r.v == null) return 0; var n = 0; for (x in r.v) n += x; return n }
fun maps(r: R): String { if (r.m == null) return ""; var t = ""; for (x in r.m) t += x.key; for ((k, v) in r.m) t += k + v; return t }
fun strings(r: R): String { if (r.c == null) return ""; var t = ""; for (x in r.c) t += x + 1; return t }
fun ranges(r: R): String { if (r.r == null || r.p == null || r.u == null) return ""; var t = ""; for (x in r.r) t += x; for (x in r.p) t += x; for (x in r.u) t += x; return t }
fun iterators(r: R): Int { r.it = listOf(1, 2).iterator(); if (r.it == null) return 0; var n = 0; for (x in r.it) n += x; return n }
fun implicit(r: R) = with(r) { var t = ""; if (l != null) for (x in l) t += x.length; t }
fun R.ext(): String { if (l == null) return ""; var t = ""; for (x in l) t += x; return t }
var top: List<Int>? = listOf(1, 2)
fun tops(): Int { if (top == null) return 0; var n = 0; for (x in top) n += x; return n }
fun captured(): Int { var l: List<Int>? = listOf(1, 2); val f = { l = null }; if (l == null) return 0; var n = 0; for (x in l) n += x; f(); return n }
fun inLambda(): Int { var l: List<Int>? = listOf(1, 2); var n = 0; val f = { if (l != null) for (x in l) n += x }; f(); l = null; f(); return n }
fun main() {
    val r = R()
    println("${r.own()} ${arrays(r)} ${lists(r)} ${getters(r)} ${maps(r)} ${strings(r)} ${ranges(r)} ${iterators(r)} ${implicit(r)} ${r.ext()}")
    println("${tops()} ${captured()} ${inLambda()}")
}
// CASE: iterators of nullable receivers come first
class Box(val n: Int)
operator fun Box?.iterator(): Iterator<String> = listOf("ext").iterator()
class Own { operator fun iterator() = listOf("own").iterator() }
operator fun Own?.iterator(): Iterator<Int> = listOf(1).iterator()
class R { var b: Box? = Box(1); var o: Own? = Own(); var i: Iterable<Any>? = listOf("s"); val g: Iterable<Any> get() = listOf("s"); var e: Array<out Any>? = arrayOf("t") }
fun a(r: R): String { if (r.b == null) return ""; var t = ""; for (x in r.b) t += x; return t }
fun b(r: R): String { if (r.o == null) return ""; var t = ""; for (x in r.o) t += x; return t }
fun d(o: Own?): String { if (o == null) return ""; var t = ""; for (x in o) t += x; return t }
fun main() { val r = R(); println("${a(r)} ${b(r)} ${d(r.o)}") }
// CASE: loops that no smart cast allows
// NAMES:
class R { var l: List<String>? = null; val g: Iterable<Any> get() = listOf("s"); var a: Any = 1; var m: MutableList<Int>? = null; var n: R? = null; var s: String? = null }
class V { var a: Any? = null; var e: Array<String>? = null; var i: IntArray? = null; var m: Map<Int, Int>? = null }
fun a(r: R) { for (x in r.l) {} }
fun b(r: R) { if (r.l != null) { r.l = null; for (x in r.l) {} } }
fun c(r: R) { if (r.g is List<*>) for (x in r.g) { val s: String = x } }
@Suppress("UNCHECKED_CAST") fun d(r: R) { r.g as List<String>; for (x in r.g) x.length }
fun e(r: R) { if (r.a is Number) for (x in r.a) {} }
fun g(r: R) { if (r.l != null) { println(r.l.size); for (x in r.l) {} } }
fun i(r: R) { if (r.l != null || r.m != null) for (x in r.l) {} }
fun j(r: R) { if (r.l != null) for (x in r.m) {} }
fun k(r: R) { if (r.n?.l != null) for (x in r.n.l) {} }
fun l(r: R) { if (r.n?.l != null) for (x in r.n?.l) {} }
fun m(r: R) { if (r.l != null) for (x: Int in r.l) {} }
fun n(r: R) { if (r.s != null) for (x in 0..r.s.length) {} }
fun o(r: R) { if (r.s != null) for (x in r.s) { val y: String = x } }
fun p(r: R) { if (r.l != null) for (x in (r.l)) {} }
fun q(r: R) { if (r.l != null) for (x in r.l ?: listOf()) {} }
fun r(v: V) { if (v.a is String) for (x in v.a) {} }
fun s(v: V) { if (v.a is Map<*, *>) for (x in v.a) {} }
fun u(v: V) { for (x in v.e) {}; for (x in v.i) {}; for (x in v.m) {} }
fun v(v: V) { if (v.a is Iterator<*>) for (x in v.a) {} }
fun main() {}
