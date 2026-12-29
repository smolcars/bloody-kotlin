// CASE: casts of null to classes named as Java does
// FILE: lib/Lib.kt
package lib

inline fun <reified T> reified(x: Any?) = x as T
inline fun to(x: Any?) = x as java.lang.String
inline fun toChars(x: Any?) = x as java.lang.CharSequence

// FILE: Main.kt
import lib.*

fun message(f: () -> Any?): String = try { "${f()}" } catch (e: Throwable) { e.message ?: "$e" }

fun main() {
    println(message { null as java.lang.String })
    println(message { null as java.lang.Object })
    println(message { null as java.lang.Integer })
    println(message { null as java.lang.CharSequence })
    println(message { null as java.lang.Comparable<String> })
    println(message { null as java.lang.Iterable<String> })
    println(message { null as java.util.List<String> })
    println(message { null as java.util.Map<String, Int> })
    println(message { null as java.util.Collection<java.lang.String> })
    println(message { null as java.util.Iterator<String> })
    println(message { null as java.util.Set<String> })
    println(message { null as java.util.ListIterator<String> })
    println(message { null as java.util.Map.Entry<String, Int> })
    println(message { null as java.lang.Number })
    println(message { null as java.lang.Throwable })
    println(message { null as java.lang.annotation.Annotation })
    println(message { null as java.lang.Enum<*> })
    println(message { null as java.lang.Cloneable })
    println(message { null as java.util.ArrayList<java.lang.Object> })
    println(message { null as Array<java.lang.String> })
    println(message { null as List<java.lang.String> })
    println(message { null as kotlin.String })
    println(message { null as Any })
    println(message { to(null) })
    println(message { toChars(null) })
    println(message { reified<java.lang.String>(null) })
    println(message { reified<java.lang.Object>(null) })
    println(message { reified<List<java.lang.String>>(null) })
    println(message { reified<java.util.List<String>>(null) })
    println(message { reified<java.lang.Number>(null) })
    println(message { null as? java.lang.String })
    println(message { null is java.lang.String })
    println(message { "a" as? java.lang.String })
    println(message { "a" is java.lang.String })
    println(message { "a" as java.lang.String })
    println(message { 1 as java.lang.String })
    println(message { reified<java.lang.String>(1) })
    println(java.lang.String::class)
    println(java.lang.Object::class.qualifiedName)
}
