// A library's functions that an import gives come before the standard
// library's of the same names, unless they can't take the arguments.
// FILE: lib/Lib.kt
package mk2

fun check(b: Boolean) { println("mk2.check $b") }
fun require(b: Boolean, m: () -> Any) { println("mk2.require ${m()}") }
fun error(m: Any): Nothing { println("mk2.error $m"); throw RuntimeException("x") }
fun TODO(m: String): Nothing { println("mk2.TODO $m"); throw RuntimeException("x") }
fun <T : Any> requireNotNull(x: T?): T { println("mk2.rnn"); return x!! }
fun checkNotNull(x: String?): String { println("mk2.cnn"); return x ?: "null!" }
fun println(x: String) { kotlin.io.println("mk2.println $x") }
fun arrayOf(vararg x: Int): String = "mk2.arrayOf"
fun intArrayOf(vararg x: Int): String = "mk2.intArrayOf"
fun arrayOfNulls(x: Int): String = "mk2.arrayOfNulls"
fun <T> emptyArray(): String = "mk2.emptyArray"
fun <T> listOf(x: T): String = "mk2.listOf"
fun <T> lazy(f: () -> T): String = "mk2.lazy"
fun repeat(n: Int, f: (Int) -> Unit) { kotlin.io.println("mk2.repeat") }
fun <T> run(f: () -> T): String = "mk2.run"
fun <T> synchronized(l: Any, f: () -> T): String = "mk2.synchronized"
fun <T> T.let(f: (T) -> Unit): String = "mk2.let"
fun <T> T.also(f: (T) -> Unit): String = "mk2.also"
fun assert(b: Boolean) { kotlin.io.println("mk2.assert") }
fun String.trimIndent(): String = "mk2.trimIndent"
fun <T> enumValues(): String = "mk2.enumValues"
fun buildString(f: StringBuilder.() -> Unit): String = "mk2.buildString"
fun maxOf(a: Int, b: Int): String = "mk2.maxOf"
fun <T> typeOf(): String = "mk2.typeOf"
fun String(): String = "mk2.String()"
infix fun <A, B> A.to(b: B): String = "mk2.to"
fun Any?.toString(): String = "mk2.toString"
operator fun String?.plus(x: Any?): String = "mk2.plus"
inline fun <reified T : Any> check(noinline predicate: (T) -> Unit): T {
    val file = java.io.File("a/b") as T
    predicate(file)
    return file
}
fun name(f: java.io.File): String = f.name
// FILE: Main.kt
import mk2.*
fun t(f: () -> Any?) { try { kotlin.io.println(f()) } catch (e: Throwable) { kotlin.io.println(e) } }
fun main() {
    t { check(false) }
    t { require(true) { "m" } }
    t { error("e") }
    t { TODO("e") }
    t { TODO() }
    t { requireNotNull("e") }
    t { requireNotNull("e") { "lazy" } }
    t { val s: String? = null; checkNotNull(s) }
    t { println("e") }
    t { println(1) }
    t { arrayOf(1, 2) }
    t { intArrayOf(1, 2) }
    t { arrayOfNulls(1) }
    t { emptyArray<String>() }
    t { listOf(1) }
    t { lazy { 1 } }
    t { repeat(2) { } }
    t { run { 1 } }
    t { synchronized("") { 1 } }
    t { 1.let { } }
    t { 1.also { } }
    t { assert(false) }
    t { "  a".trimIndent() }
    t { enumValues<AnnotationTarget>() }
    t { buildString { } }
    t { maxOf(1, 2) }
    t { typeOf<String>() }
    t { String() }
    t { 1 to 2 }
    val n: String? = null
    t { n.toString() }
    t { n + 1 }; more()
}
fun more() {
    kotlin.io.println(arrayOf("a").size)
    kotlin.io.println(intArrayOf().length)
    kotlin.io.println(emptyArray<Int>().length)
    check(true) { "x" }
    kotlin.io.println(name(check { file -> kotlin.io.println(file.parentFile) }))
}
