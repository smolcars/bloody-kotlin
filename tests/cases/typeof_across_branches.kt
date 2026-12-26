// typeOf<T>() is a null in the library's code until it is copied. Its value must survive a branch.
// FILE: lib/lib.kt
package lib
import kotlin.coroutines.*
import kotlin.reflect.*
inline fun <reified T> kept(c: Boolean): KType { val t = typeOf<T>(); if (c) print("+ "); return t }
inline fun <reified T> either(c: Boolean) = listOf(if (c) typeOf<T>() else typeOf<List<T?>>())
inline fun <reified T> caught(): KType? = try { typeOf<T>() } catch (e: IllegalStateException) { null }
inline fun <reified T> real(c: Boolean): String {
    var s: String? = null
    val t = typeOf<T>()
    val wide = 5L
    if (c) print("+ ")
    return "${listOf(s, t)} ${s?.length} $wide"
}
inline fun <reified T> loop(n: Int): Any? { var last: Any? = null; for (i in 0 until n) { val t = typeOf<T>(); if (last != null) print("$last "); last = t }; return last }
inline fun <reified T> inLambda(c: Boolean) = { val d = 2.0; val t = typeOf<T>(); if (c) print("+ "); "$t $d" }
inline fun <reified T> inObject(c: Boolean) = object {
    val none: String? = null
    fun go(a: Long): String { val n = none; val t = if (c) typeOf<T>() else null; for (i in 1..2) print("$i "); return "$a $t ${n?.length}" }
}.go(7)
suspend inline fun <reified T> suspended(f: suspend () -> Unit): KType { val t = typeOf<T>(); f(); return t }
fun start(f: suspend () -> Unit) = f.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
// FILE: Main.kt
import lib.*
import kotlin.coroutines.*
inline fun <reified T> again(c: Boolean) = "${kept<T>(c)} ${either<List<T>>(c)} ${inLambda<T>(c)()}"
fun main() {
    println("${kept<String>(true)} ${kept<Int>(false)}")
    println("${either<String>(true)} ${either<Int>(false)}")
    println("${caught<Array<String>>()} ${real<String>(true)} ${real<Int?>(false)}")
    println("${loop<String>(3)} ${loop<Int>(0)}")
    println("${inLambda<String>(true)()} ${inLambda<Int>(false)()}")
    println("${inObject<String>(true)} ${inObject<Int>(false)}")
    println("${again<String>(true)} ${again<Int?>(false)}")
    start { println(suspended<List<String>> { suspendCoroutine<Unit> { it.resume(Unit) } }) }
}
