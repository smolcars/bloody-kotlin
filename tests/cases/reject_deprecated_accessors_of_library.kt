// A setter of a library that is an error itself, though its property only has a warning, isn't used in place of a hidden one. The level of the property counts for `++`, `+=` and references.
// CASE: a hidden getter
// REJECT: unresolved reference: p
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@Deprecated("warn") @set:Deprecated("err", level = DeprecationLevel.ERROR) @get:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
// FILE: Main.kt
import lib.*
fun main() { "".p = 1 }
// CASE: a hidden getter of a member extension
// REJECT: unresolved reference: p
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
class C { @Deprecated("warn") @set:Deprecated("err", level = DeprecationLevel.ERROR) @get:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") } }
// FILE: Main.kt
import lib.*
fun main() { with(C()) { "".p = 1 } }
// CASE: after a hidden setter
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@Deprecated("warn") @set:Deprecated("err", level = DeprecationLevel.ERROR) @get:JvmName("a") @set:JvmName("b") var Any.p: Int get() = 2; set(v) { println("any") }
// FILE: Main.kt
import lib.*
fun main() { "".p = 1 }
// CASE: `++` of an extension whose accessors have warnings
// REJECT: is deprecated with level ERROR
// FILE: lib/P.kt
package lib
@Deprecated("P", level = DeprecationLevel.ERROR) @get:Deprecated("G", level = DeprecationLevel.WARNING) @set:Deprecated("S", level = DeprecationLevel.WARNING) var String.p: Int get() = 1; set(v) { println(v) }
// FILE: Main.kt
import lib.*
fun main() { "".p++; println("i") }
// CASE: `+=` of a member whose accessors have warnings
// REJECT: is deprecated with level ERROR
// FILE: lib/P.kt
package lib
class C { @Deprecated("P", level = DeprecationLevel.ERROR) @get:Deprecated("G", level = DeprecationLevel.WARNING) @set:Deprecated("S", level = DeprecationLevel.WARNING) var p: Int = 1 }
// FILE: Main.kt
import lib.*
fun main() { C().p += 1; println("u") }
// CASE: a reference to an extension whose getter has a warning
// REJECT: is deprecated with level ERROR
// FILE: lib/P.kt
package lib
@Deprecated("P", level = DeprecationLevel.ERROR) @get:Deprecated("G", level = DeprecationLevel.WARNING) var String.p: Int get() = 1; set(v) { println(v) }
// FILE: Main.kt
import lib.*
fun main() { println(String::p.get("")) }
// CASE: a reference to a member whose getter has a warning
// REJECT: is deprecated with level ERROR
// FILE: lib/P.kt
package lib
class C { @Deprecated("P", level = DeprecationLevel.ERROR) @get:Deprecated("G", level = DeprecationLevel.WARNING) var p: Int = 1 }
// FILE: Main.kt
import lib.*
fun main() { println(C::p.get(C())) }
// CASE: a property at top level after a hidden setter
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:Deprecated("err", level = DeprecationLevel.ERROR) var p: Int = 5
// FILE: Main.kt
import lib.*
fun main() { with("") { p = 3 } }
// CASE: a member after a hidden setter
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
class C { @Deprecated("warn") @set:Deprecated("err", level = DeprecationLevel.ERROR) var p: Int = 5 }
// FILE: Main.kt
import lib.*
fun main() { with(C()) { with("") { p = 3 } } }
// CASE: a marker at top level after a hidden setter
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/P.kt
package lib
@RequiresOptIn(level = RequiresOptIn.Level.ERROR) annotation class M
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println("hidden") }
@set:M var p: Int = 5
// FILE: Main.kt
import lib.*
fun main() { with("") { p = 3 } }
