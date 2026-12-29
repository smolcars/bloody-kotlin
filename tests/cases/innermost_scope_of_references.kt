// For a type variable, a reference names what the innermost scope has, whatever type the outer ones have
class A {
    val p = "member"
    fun s(x: String) = "member$x"
    fun q() = 1
}

val p = 5
fun s(x: Int) = "top$x"
fun q(x: Int) = "top$x"

fun <T> id(x: T): T = x
fun <A, B> applied(a: A, f: (A) -> B): B = f(a)
fun <T : (Int) -> Any> bounded(x: T): Any = x(3)

fun box(): String {
    with(A()) {
        if (id(::p).get().length != 6) return "property"
        val z = id(::s)
        if (z("1") != "member1") return "other parameter: ${z("1")}"
        if (id(::q)() + 1 != 2) return "fewer parameters"
        if (applied(1, ::s) != "top1") return "function type"
        if (bounded(::s) != "top3") return "bound"
    }
    return "OK"
}

fun main() = println(box())
