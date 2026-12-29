// A call of a local extension where nothing around has the type that it extends.
// FILE: Main.kt
// CASE: other receivers
// MESSAGES: -Xrender-internal-diagnostic-names
class B
class D { fun m() { fun B.local() {}; local() } }
fun a() { fun B.local() {}; local() }
fun b() { fun B.local() {}; with("K") { local() } }
fun c() { fun B.local() {}; "".local(); local(1) }
fun d() { fun B.local(x: Int) {}; with("K") { local(1) }; with("K") { local() } }

fun main() {}
// CASE: function of the same name that needs none
class B
fun outer(s: String) = "function $s"

fun main() {
    fun B.outer(s: String): Int = 1
    fun B.println(x: Any) {}
    val x: String = outer("a")
    println(x)
    println(with("K") { outer("a").length })
    println(with(B()) { outer("a").inc() })
}
