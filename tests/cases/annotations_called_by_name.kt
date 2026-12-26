// A call of an imported annotation class makes the annotation, though a
// Kotlin class of the default imports has its name: one of a library is an
// interface on the JVM, but has a constructor.
// FILE: lib/Lib.kt
package lib
annotation class Deprecated(val since: Int)
annotation class Suppress
// FILE: Main.kt
import java.lang.annotation.ElementType
import java.lang.annotation.Repeatable
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import java.lang.annotation.Target
import lib.Deprecated
import lib.Suppress

annotation class Policy(val keep: Retention = Retention(RetentionPolicy.SOURCE), val on: Target = Target(ElementType.FIELD, ElementType.TYPE))

fun main() {
    println("${Policy().keep.value} ${Policy().on.value.size}")
    println(Retention(RetentionPolicy.CLASS))
    println((Repeatable(Policy::class) as Any) is java.lang.annotation.Repeatable)
    println("${Deprecated(3)} ${Suppress()}")
}
