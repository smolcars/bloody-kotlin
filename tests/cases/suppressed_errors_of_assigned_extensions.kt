// Assignments to extension properties whose errors a `@Suppress` around them leaves out.
// CASE: a qualified constant
// FILE: lib/P.kt
package lib
@Deprecated("warn") @set:Deprecated("err", level = DeprecationLevel.ERROR) var String.p: Int get() = 1; set(v) { println("p $v") }
// FILE: Main.kt
import lib.*
object D { const val KEY = "DEPRECATION_ERROR" }
@Suppress(D.KEY) fun main() { "".p = 7 }
