// FILE: lib/Lib.kt
package lib

annotation class Tag<T>
annotation class Marker
// FILE: Main.kt
import lib.*

fun main() {
    val tag = Tag<String>()
    val same: Tag<String> = Tag()
    println(tag == same)
    println(tag)
    println(Marker())
    println(listOf(tag, Marker()).map { it.annotationClass.java.name })
}
