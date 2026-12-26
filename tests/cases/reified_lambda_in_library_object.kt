// An object of an inline function doesn't use T itself, only the lambdas in it do.
// FILE: lib/lib.kt
package lib
import kotlin.reflect.typeOf
inline fun <reified T> types() = object { val a = { listOf(typeOf<T>()) }; fun go() = a() }.go()
inline fun <reified T> check(x: Any?) = object { val a = { x is T }; fun go() = a() }.go()
inline fun <reified T> lazily() = object { val p by lazy { typeOf<List<T>>() }; override fun toString() = "$p" }.toString()
inline fun <reified T> deep(x: Any?) = object { fun go() = object { val a = { { x as? T } }; fun go() = a()() }.go() }.go()
inline fun <reified T> passed(crossinline f: () -> Any?) = object { val a = { listOf(T::class, f()) }; fun go() = a() }.go()
inline fun <reified T> plain(x: Any?) = object { fun go() = x is T }.go()
inline fun same(x: Any?) = object { val a = { x }; fun go() = a() }.go()
// FILE: lib/part.kt
@file:JvmMultifileClass
@file:JvmName("Parts")
package lib
inline fun <reified T> inPart(x: Any?) = object { val a = { x is T }; fun go() = a() }.go()
// FILE: Main.kt
import lib.*
inline fun <reified T> again(x: Any?) = listOf(check<T>(x), check<Array<T>>(arrayOf("")), deep<T>(x), inPart<T>(x))
fun main() {
    println(types<Int?>())
    println("${check<String>("")} ${check<String>(1)} ${check<Int?>(null)}")
    println(lazily<Map<String, *>>())
    println("${deep<String>("d")} ${deep<Int>("d")}")
    println(passed<String> { 1 })
    println("${plain<Int>(1)} ${plain<Long>(1)} ${same("s")}")
    println("${inPart<String>("")} ${inPart<Int>("")}")
    println("${again<String>("s")} ${again<Int>("s")}")
}
