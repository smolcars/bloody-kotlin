// An assignment that a `@Suppress` isn't for, on the line that the code of the `@Suppress` ends on. Its error isn't suppressed.
// CASE: the receiver
// REJECT: unresolved reference: p
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
fun main() { (@Suppress("DEPRECATION_ERROR") "").p = 3 }
// CASE: the receiver, of a library
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { (@Suppress("DEPRECATION_ERROR") "").p = 3 }
// CASE: a call before it
// REJECT: unresolved reference: p
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
fun main() { (@Suppress("DEPRECATION_ERROR") println("x")); "".p = 3 }
// CASE: a call before it, of a library
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { (@Suppress("DEPRECATION_ERROR") println("x")); "".p = 3 }
// CASE: a statement before it
// REJECT: unresolved reference: p
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
fun main() { @Suppress("DEPRECATION_ERROR") println("x"); "".p = 3 }
// CASE: a statement before it, of a library
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { @Suppress("DEPRECATION_ERROR") println("x"); "".p = 3 }
// CASE: a variable before it
// REJECT: unresolved reference: p
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
fun main() { @Suppress("DEPRECATION_ERROR") val s = ""; s.p = 3 }
// CASE: a variable before it, of a library
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { @Suppress("DEPRECATION_ERROR") val s = ""; s.p = 3 }
// CASE: `+=`
// REJECT: unresolved reference: p
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
fun main() { (@Suppress("DEPRECATION_ERROR") "").p += 3 }
// CASE: `+=`, of a library
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { (@Suppress("DEPRECATION_ERROR") "").p += 3 }
// CASE: `++`
// REJECT: unresolved reference: p
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
fun main() { (@Suppress("DEPRECATION_ERROR") "").p++ }
// CASE: `++`, of a library
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { (@Suppress("DEPRECATION_ERROR") "").p++ }
// CASE: a hidden getter
// REJECT: unresolved reference: p
// FILE: lib/P.kt
package lib
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("p $v") }
// FILE: Main.kt
import lib.*
fun main() { (@Suppress("DEPRECATION_ERROR") "").p = 3 }
// CASE: a scope
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { with(@Suppress("DEPRECATION_ERROR") "") { p = 3 } }
// CASE: a level that is only on the setter
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@Deprecated("warn") @set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { (@Suppress("DEPRECATION_ERROR") "").p = 3 }
// CASE: a type
// REJECT: unresolved reference: p
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
fun main() { (@Suppress("ASSIGNMENT_TYPE_MISMATCH") "").p = "x" }
// CASE: a type of a call
// REJECT: unresolved reference: p
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any $v") }
fun main() { "".p = (@Suppress("ASSIGNMENT_TYPE_MISMATCH") 1).toString() }
