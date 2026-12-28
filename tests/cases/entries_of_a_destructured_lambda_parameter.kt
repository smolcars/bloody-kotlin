// NAMES:
@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class Ann
data class A(val x: Int, val y: String)
fun foo(block: (A) -> Unit) {}
fun takeString(s: String) {}
fun bar() {
    foo { [a, @Ann b] -> }
    foo { [c, c] -> takeString(c) }
}
