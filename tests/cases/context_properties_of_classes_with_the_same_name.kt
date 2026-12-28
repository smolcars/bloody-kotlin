// OPTIONS: -jvm-default=disable
// The context parameters of two properties are lists of different classes that are both called `X`.
interface A { context(a: List<p.X>) val x: Int get() = a.size }
interface B { context(a: List<q.X>) val x: String }
class C : B, A { context(a: List<q.X>) override val x: String get() = "b" }
context(a: List<p.X>) fun of_a(v: A) = v.x
context(a: List<q.X>) fun of_b(v: B) = v.x
fun main() {
    println(with(listOf(p.X())) { of_a(C()) })
    println(with(listOf(q.X())) { of_b(C()) })
}
// FILE: p.kt
package p
class X
// FILE: q.kt
package q
class X
