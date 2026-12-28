// LIBRARY OPTIONS: -Xallow-kotlin-package
// FILE: lib/Declared.kt
// Functions that take or return a kotlin.Result keep their names, also in a program that declares it, as the standard library does.
package kotlin

@JvmInline
public value class Result<out T>(val value: Any?)

interface Continues<in T> {
    fun resumeWith(result: Result<T>)
}

class Holder(var result: Result<Int>) {
    fun <R : Result<Int>> bounded(r: R) = r.hashCode()
}

fun <T> top(r: Result<T>, n: Int) = n
// FILE: Main.kt
fun main() {
    for (name in listOf("Continues", "Holder", "DeclaredKt")) {
        val c = Class.forName("kotlin.$name")
        c.declaredMethods.map { "${it.name}(${it.parameterTypes.joinToString { p -> p.simpleName }})" }.sorted().forEach { println("$name.$it") }
        c.declaredConstructors.map { it.parameterCount }.sorted().forEach { println("$name $it") }
    }
}
