// After a for loop, the smart casts are those of its end and of its breaks.
class Box(val text: String?) { operator fun plus(i: Int) = Box("$text$i") }
fun find(l: List<String?>): Int { var r: String? = null; for (s in l) { if (s != null) { r = s; break } }; return r?.length ?: -1 }
fun last(l: List<String?>): String { var r: String? = "x"; r = "y"; for (s in l) { if (s == null) break; r = s }; return r }
fun nested(l: List<List<Int>>): Int { var best: Int? = 0; best = 1; o@ for (a in l) for (x in a) { if (x > 3) break@o; best += x }; return best }
fun main() {
    var b: Box? = null
    b = Box("ok")
    if (b.text != null) {
        for (i in 0..1) { if (i == 1) break; b += i }
        println(b.text)
    }
    println(find(listOf(null, "ab"))); println(last(listOf("p", "qq", null))); println(nested(listOf(listOf(1, 2), listOf(3, 4))))
    var c: Box? = Box("c")
    for (i in 0..3) { if (c == null) break; if (i == 2) { c = null; continue }; println(c.text) }
    println(c)
    var s: Any = 1
    for (i in 0..3) { if (s is Int) { s = "s"; break } }
    println(s)
    var t: Any = "t"
    for (i in 0..3) { if (t !is String) continue; t = t + i; break }
    println(t)
}
