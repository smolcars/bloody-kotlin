// What an argument proves of a variable holds for the arguments after it,
// also when it decides between a member and another function.
class R {
    fun show(n: Int, s: String) = "member"
    fun test(s: String?, a: Any) {
        println(show(len(s!!), s) + " " + show(len(a as String), a))
        println(show(1, a) + " " + R().show(len(a), a))
    }
}
fun R.show(n: Int, s: Any?) = "extension"
fun show(n: Int, s: Any?) = "function"
fun len(s: String) = s.length

fun other(r: R, a: Any) = r.show(1, a) + " " + r.show(len(a as String), a)

fun main() {
    R().test("a", "b")
    println(other(R(), "a"))
}
