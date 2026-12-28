// A class that implements a function type converts to a fun interface only if the types of the parameters and the result fit.
fun interface Make<T> { fun make(): T }
fun interface Test<T> { fun test(x: T): Boolean }
class Longer : (String) -> Boolean { override fun invoke(x: String) = x.length > 2 }
class NoArgument : () -> Boolean { override fun invoke() = true }
fun <T> with(t: Make<T>, f: () -> Unit) { println("own") }
fun <T> run(t: Test<T>, f: () -> Unit) { println("own") }

class A {
    fun <T> go(t: Test<T>, f: () -> Unit) = "member"
    fun block(a: String, b: String) = "member"
}
fun A.go(t: () -> Boolean, f: () -> Unit) = "extension"

// Neither extension is better than the other, but the variable comes before both.
fun A.block(a: Int, b: Any) = "one"
fun A.block(a: Any, b: Int) = "two"
fun one() = 1
fun ofVariable(a: A, block: A.(Int, Int) -> String) = a.block(one(), one())

// A property that isn't null here comes before the variable, in the lambda of a builder too.
class Box(val block: ((Any) -> String)?)
fun ofProperty(b: Box, block: Box.(Any) -> String) = buildList { if (b.block != null) add(b.block(1)) }

// Nor do extensions come before the property of an implicit receiver.
class Implicit(val block: Implicit.(Int, Int) -> String) { fun block(x: String) = x }
class Implicit2(val block: Implicit2.(Int, Int) -> String) { fun block(x: String, y: String) = x + y }
fun Implicit.block(a: Int, b: Any) = "one"
fun Implicit.block(a: Any, b: Int) = "two"
fun Implicit2.block(a: Int, b: Any) = "one"
fun Implicit2.block(a: Any, b: Int) = "two"

// A hidden `val` doesn't hide the `var` of another bound.
interface HiddenVal { @Deprecated("", level = DeprecationLevel.HIDDEN) val foo: CharSequence }
interface WideVar { var foo: Any? }
fun <T> assign(a: T) where T : HiddenVal, T : WideVar { a.foo = null }

fun main() {
    with(Longer()) { println("library") }
    run(Longer()) { println("library") }
    val implicit = Implicit { _, _ -> "property" }
    val implicit2 = Implicit2 { _, _ -> "property" }
    println(with(implicit) { block(one(), one()) } + with(implicit2) { block(one(), one()) })
    println(A().go(NoArgument()) { })
    lists.call(); same.call(); numbers.call()
    println(ofVariable(A()) { _, _ -> "variable" })
    println(ofProperty(Box { "property" }) { "variable" })
}
// FILE: lists.kt
package lists

import NoArgument

fun interface Make<T> { fun make(): List<T> }
fun <T> with(t: Make<T>, f: () -> Unit) { println("own") }
fun call() = with(NoArgument()) { println("library") }
// FILE: same.kt
package same

fun interface Same<T> { fun same(x: T): T }
class OfText : (String) -> Boolean { override fun invoke(x: String) = true }
class OfAny : (Any) -> String { override fun invoke(x: Any) = "$x" }
fun <T> with(t: Same<T>, f: () -> Unit) { println("own") }
fun call() { with(OfText()) { println("library") }; with(OfAny()) { println("library") } }
// FILE: numbers.kt
package numbers

import NoArgument

fun interface Make<T : Number> { fun make(): T }
fun <T : Number> with(t: Make<T>, f: () -> Unit) { println("own") }
fun call() = with(NoArgument()) { println("library") }
