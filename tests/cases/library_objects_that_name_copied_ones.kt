// An object of a library's inline function gets a class of its own in each copy if its signature names a type parameter. So do the
// lambdas and objects that capture it, and arrays have elements of that class.
import l.*

fun main() {
    println(inLambda<Int>()()); println(inObject<Int>()); println(inVariable<Int>()()); println(inAnotherLambda<Int>()()())
    println(inArray<Int>()); println(inArrays<Int>()); println(reifiedInLambda<Int>()())
    println(takesTest<String, Int> { it == "a" }("a")); println(takesTestOnly<String> { it == "a" }("b"))
    println(testsBeside<Int> { it > 1 }(2)); println(testsBesideVariable<Int> { it > 1 }(2)); println(testsInObject<Int> { it > 1 })
    println(besideReified<Long> { it == "a" }); println(namesNested<Int>()); println(lambdaNamesNested<Int>()())
}
// FILE: lib/l.kt
package l

abstract class Base<T>
inline fun <T> inLambda(): () -> String {
    val o = object : Base<T>() { override fun toString() = "object" }
    return { "lambda with $o" }
}
inline fun <T> inObject(): Any {
    val o = object : Base<T>() { override fun toString() = "object" }
    return object { override fun toString() = "another with $o" }
}
inline fun <T> inVariable(): () -> String {
    var o = object : Base<T>() { var count = 0; override fun toString() = "object ${count++}" }
    val f = { "${o.count} in $o" }
    o = o
    return f
}
inline fun <T> inAnotherLambda(): () -> (() -> String) {
    val o = object : Base<T>() { override fun toString() = "object" }
    val f = { "$o" }
    return { { "a lambda with ${f()}" } }
}
inline fun <T> inArray(): String {
    val o = object : Base<T>() { val name = "object" }
    val all = arrayOf(o, o)
    all[1] = o
    return all.joinToString { it.name }
}
inline fun <T> inArrays(): String {
    val o = object : Base<T>() { val name = "object" }
    val all = Array(2) { arrayOf(o) }
    return all.joinToString { it[0].name }
}
inline fun <reified T> reifiedInLambda(): () -> String {
    val o = object : Base<T>() { override fun toString() = "${T::class.java}" }
    return { "lambda with $o" }
}
inline fun <T, reified R> takesTest(crossinline check: (T) -> Boolean): (T) -> String {
    val o = object : Base<T>() { fun test(value: T) = "${check(value)} ${R::class.java}" }
    return { o.test(it) }
}
inline fun <T> takesTestOnly(crossinline check: (T) -> Boolean): (T) -> String {
    val o = object { fun test(value: T) = "${check(value)}" }
    return { o.test(it) }
}
inline fun <T> testsBeside(crossinline check: (T) -> Boolean): (T) -> String {
    val o = object : Base<T>() { val name = "object" }
    return { if (check(it)) o.name else "none" }
}
inline fun <T> testsBesideVariable(crossinline check: (T) -> Boolean): (T) -> String {
    var o = object : Base<T>() { val name = "object" }
    return { if (check(it)) o.name.also { o = o } else "none" }
}
inline fun <T> testsInObject(crossinline check: (T) -> Boolean): Any {
    val o = object : Base<T>() { override fun toString() = "object" }
    return object { val inner = o; fun test(x: T) = check(x); override fun toString() = "another with $inner" }
}
inline fun <reified R> besideReified(crossinline check: (String) -> Boolean): Any {
    val o = object { fun test(value: String) = check(value) }
    return object { override fun toString() = "${o.test("a")} ${R::class.java.name}" }
}
inline fun <T> namesNested(): String {
    val o = object : Base<T>() { val inner = object { val name = "nested" } }
    return o.inner.name
}
inline fun <T> lambdaNamesNested(): () -> String {
    val o = object : Base<T>() { val inner = object { val name = "nested" } }
    val inner = o.inner
    return { inner.name }
}
