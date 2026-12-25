// Calls of a function beside others of its name in another scope, nested so deep that checking
// an argument twice for each would take hours.
class Kt(val a: Any?) { override fun toString() = "K$a" }
fun Kt(a: String) = "($a)"
fun show(a: Int) = a + 1
fun String.trim(a: String) = "$this$a"
class C(val prop: (Int) -> Int) {
    fun show(a: String) = "<$a>"
    fun show(a: Int, b: Int) = a - b
    fun String.trim(a: Int) = "$this-$a"
    fun prop(a: String) = "p$a"
    fun member() = show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show("s"))))))))))))))))))))))))
    fun top() = show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(show(1))))))))))))))))))))))))
    fun extension() = "x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("x".trim("s"))))))))))))))))))))))))
    fun property() = prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(1))))))))))))))))))))))))
    fun function() = prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop(prop("s"))))))))))))))))))))))))
}
fun main() {
    val c = C { it * 2 }
    println(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(1)))))))))))))))))))))))))
    println(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt(Kt("s")))))))))))))))))))))))))
    println(c.member() + c.top() + c.extension() + c.property() + c.function())
}
