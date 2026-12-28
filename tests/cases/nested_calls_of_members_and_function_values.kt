import Imported.run

// Calls in each other's arguments, each of a name that is a member and a function value: every one chooses for itself.
class A {
    fun f(a: String) = "f($a)"
    fun g(a: Int) = "g($a)"
    fun h(a: Any, b: () -> Int) = b() + 1
    fun k(a: String, b: String) = "k($a, $b)"
}
fun plain(a: A, f: A.(Int) -> String, g: A.(String) -> Int) {
    println(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(1))))))))))))))))
    println(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(2))))))))))))))))
    println("${a.g(a.g(a.g(a.f(a.f(a.g(a.f(a.g(3))))))))} ${a.g(4)}")
}
fun lambdas(a: A, h: A.(String, () -> Int) -> String) {
    println(a.h(a.h(a.h(a.h(a.h(a.h(a.h(a.h(a.h(a.h(1) { 1 }) { 2 }) { 3 }) { 4 }) { 5 }) { 6 }) { 7 }) { 8 }) { 9 }) { 10 })
    println(a.h(a.h(a.h("a") { 1 }) { 2 }) { a.h(a.h(1) { 3 }) { 4 } })
}
fun inside(a: A, k: A.(Int) -> String, m: A.(Int, Int) -> Int) = with(a) {
    println(k(this, 1) + k(k(this, 2), k(k(this, 3), k(k(this, 4), k(this, 5)))))
    println(m(this, m(this, m(this, m(this, m(this, m(this, m(this, m(this, 1, 2), 3), 4), 5), 6), 7), 8), 9))
}
fun casts(a: A, x: Any, f: A.(Int) -> String) {
    if (x is Int) println(a.f(x) + a.f(a.f(x))) else if (x is String) println(a.f(x) + a.f(a.f(x)))
    println(listOf(1, 2).map { a.f(it) + a.f(a.f(it)) } + listOf("a").map { a.f(it) + a.f(a.f(it)) })
}
val take: A.(Int) -> Int = { it }
fun take(b: Boolean) = false
fun text(): String = "x"
/// `take(text())` is tried with the `String` first, and then with the companion object, which has a member for it.
class Receivers {
    fun String.t() = take(text())
    fun String.twice() = take(take(text()))
    fun both() = "abc".t() + "abc".twice()
    companion object { fun take(s: String) = "companion $s" }
}
/// `run(text())` is tried with the companion object first, which has no such member, and then with the imported object.
object Imported { fun run(s: String) = "object $s" }
val run: A.(Int) -> Int = { it }
class Objects {
    fun go() = run(text()) + run(run(text()))
    companion object
}
/// A safe call of a value that is itself named `let`, with and without a member of the name.
class WithLet { fun let(block: (WithLet) -> String): String = block(this) }
fun safeMember(a: WithLet?, let: WithLet.(Any) -> String) = a?.let(1)
fun safe(a: A?, let: A.(Any) -> String) = a?.let(1)

fun main() {
    println(safeMember(WithLet()) { "let $it" } + safeMember(null) { "let $it" } + safe(A()) { "let $it" })
    println(Receivers().both() + Objects().go())
    plain(A(), { "value f $it" }, { it.length })
    lambdas(A()) { s, b -> "$s ${b()}" }
    inside(A(), { "value k $it" }, { i, j -> i * 2 + j })
    casts(A(), 1) { "value $it" }
    casts(A(), "b") { "value $it" }
}
