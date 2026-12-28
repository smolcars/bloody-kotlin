// x += v in a loop keeps x's smart cast, whether it calls plusAssign or assigns x.plus(v).
class P(val n: Int) { operator fun plus(o: Int) = P(n + o); operator fun inc() = P(n + 1) }
class Q { var n = 0; operator fun plusAssign(o: Int) { n += o } }
fun after() { var l: List<String>? = null; l = listOf("a"); l += "b"; println(l.size) }
fun list() { var l: List<String>? = null; l = listOf("a"); for (i in 0..1) { l += "b"; println(l.size) }; println(l.size) }
fun plus() { var p: P? = null; p = P(1); while (p.n < 5) { p += 2 }; println(p.n) }
fun inc() { var p: P? = null; p = P(1); while (p.n < 5) { p++; ++p }; println(p.n) }
fun plusAssign() { var q: Q? = null; q = Q(); do { q += 2 } while (q.n < 5); println(q.n) }
fun assignedIfNull() { var q: Q? = null; if (q == null) q = Q(); for (i in 0..1) { q += 2; q.n++ }; println(q.n) }
fun nested() { var a: MutableList<String>? = null; a = mutableListOf(); for (i in 0..1) { for (j in 0..1) { a += "x" }; a.add("y") }; println(a.size) }
fun branches() {
    var a: MutableList<String>? = null; var b: MutableList<Int>? = null
    for (k in 0..3) when (k) {
        0 -> { a = mutableListOf(); var p = 0; while (p < 2) { a += "x$p"; p++ } }
        1 -> { b = mutableListOf(); for (i in 0 until 4L step 2) { b += 1 } }
        2 -> { if (b == null) b = mutableListOf(); for (i in 0..1) { b += i } }
    }
    println("$a $b")
}
fun several() { var a: MutableList<String>? = null; a = mutableListOf(); for (i in 0..1) { a -= "x"; a += listOf("y"); if (i == 1) { a += "z" } }; println(a.size) }
fun map() { var m: MutableMap<String, Int>? = null; m = mutableMapOf(); for (i in 0..1) { m += "x" to i; m["y"] = 1 }; println(m.size) }
fun any() { var a: Any? = null; a = "s"; for (i in 0..1) { a += "t" }; println(a.length) }
fun other() { var x: Any = P(1); x = P(2); while (x.n < 9) { x += 3 }; println(x.n) }
fun set() { var x: Set<Int>? = null; x = setOf(1); while (x.size < 3) x += x.size + 1; println(x) }
fun checked(l: List<String>?) { if (l != null) { var m = l; for (i in 0..1) { m += "x" }; println(m) } }
fun main() {
    after(); list(); plus(); inc(); plusAssign(); assignedIfNull(); nested(); branches(); several(); map(); any(); other(); set(); checked(listOf())
}
