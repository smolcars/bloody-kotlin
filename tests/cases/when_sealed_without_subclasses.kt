// A library's sealed type doesn't list its Java subclasses, and any branch covers one
// without subclasses. What no branch matches is an exception.
// FILE: lib/Failure.kt
package lib
sealed interface Failure { val code: Int get() = 1 }
// FILE: lib/Bad.java
package lib;
public class Bad implements Failure {}
// FILE: lib/Worse.java
package lib;
public class Worse implements Failure {}
// FILE: Main.kt
import lib.*

sealed interface None
fun both(f: Failure): Int = when (f) { is Bad, is Worse -> f.code }
fun one(f: Failure): String = when (f) { is Bad -> "bad" }
fun orNull(f: Failure?): String = when (f) { is Worse -> "worse"; null -> "null" }
fun none(n: None?): Int = when (n) { null -> 0 }

fun main() {
    println(both(Worse()))
    println(one(Bad()))
    println(runCatching { one(Worse()) }.exceptionOrNull()?.javaClass)
    println(orNull(null))
    println(none(null))
}
