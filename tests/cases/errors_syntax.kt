// CASE: annotations as annotation arguments
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
annotation class X(val value: Y, val y: Y)
annotation class W(val value: Array<Y>)
annotation class Y()
@X(@Y(), y = Y())
fun f1() {}
@W([@Y])
fun f2() {}
@W(arrayOf(@Y()))
fun f3() {}
@W(arrayOf(Y()))
fun f4() {}
// CASE: infix and operator calls of candidates without the modifier
// NAMES:
// OTHER COLUMNS: Main.kt:6:1
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class Example {
    fun minus(other: Example) = 0
    fun div(other: Example) = 0
}
operator infix fun Example.minus(other: Example) = ""
fun Example.div(other: Example) = ""
fun Example.rem(other: Example) = ""
fun consumeString(s: String) {}
fun a(a: Example, b: Example, xs: List<Int>) {
    consumeString(a minus b)
    a / b
    a div b
    a rem b
    xs contains 1
}
// CASE: property syntax naming a function that takes arguments
// NAMES:
class F {
    fun prop(): Int = 1
    fun bar(i: Int): Int = i
}
fun test(f: F) {
    f.prop
    f.bar
}
fun lambda(x: Int?) = x?.let l { 0 }
// CASE: incompatible modifiers on a package directive
// NAMES:
override const package p
// CASE: candidates without the convention's modifier
// NAMES:
// OTHER COLUMNS: Main.kt:27:10 Main.kt:35:5
import kotlin.reflect.KProperty
class A
infix operator fun A.plus(a: Any) {}
operator fun A.plus(a: Int) {}
class B {
    infix fun m(a: Any) {}
    fun m(a: Int) {}
    fun n(a: Int) {}
}
fun t(y: A, b: B) {
    y plus 1
    y + 1
    b m 1
    b n 1
}
class StringDelegate(val s: String) {
    operator fun getValue(a: Any?, p: KProperty<*>): Int = 42
}
fun String.provideDelegate(a: Any?, p: KProperty<*>) = StringDelegate(this)
operator fun String.getValue(a: Any?, p: KProperty<*>) = this
val test1: String by "OK"
val test2: Int by "OK"
val test3 by "OK"
class X {
    val component1 = { "UwU" }
}
operator fun X.component1(): String = "Not UwU"
fun resolveToExtension() {
    val (uwu) = X()
}
class Y {
    val component1 = { "UwU" }
}
fun noExtension() {
    val (uwu) = Y()
}
