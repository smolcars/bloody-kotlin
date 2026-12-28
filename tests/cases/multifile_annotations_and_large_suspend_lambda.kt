// The annotations of a property in a multifile class, and a suspend lambda that is a FunctionN.
// FILE: lib/part.kt
@file:JvmMultifileClass
@file:JvmName("Parts")
package lib
annotation class Marked(val name: String)
@Marked("a property") val marked: Int get() = 1
@Marked("another") var String.changed: Int
    get() = length
    set(value) {}
const val COUNT = 3
fun marks(): List<String> = Class.forName("lib.Parts").declaredMethods.filter { "$" in it.name }
    .map { "${it.name} ${it.modifiers} ${it.annotations.toList()}" }.sorted()
val large: suspend (Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int) -> Int = { a0,a1,a2,a3,a4,a5,a6,a7,a8,a9,a10,a11,a12,a13,a14,a15,a16,a17,a18,a19,a20,a21 -> yieldOnce(); a0 + a21 }
suspend fun yieldOnce() = kotlin.coroutines.suspendCoroutine<Unit> { it.resumeWith(Result.success(Unit)) }
// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
fun main() {
    marks().forEach(::println)
    println(COUNT + marked + "ab".changed)
    val mine: suspend (Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int,Int) -> Int = { a0,a1,a2,a3,a4,a5,a6,a7,a8,a9,a10,a11,a12,a13,a14,a15,a16,a17,a18,a19,a20,a21 -> yieldOnce(); a1 * a20 }
    for (f in listOf(large, mine)) println(f.javaClass.interfaces.map { it.name }.sorted())
    val both: suspend () -> Int = { large(0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21) + mine(0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21) }
    both.startCoroutine(Continuation(EmptyCoroutineContext) { println(it) })
}
