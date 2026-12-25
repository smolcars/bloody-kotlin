// REJECT: it is protected in
// A protected function-typed property of a library is not called from outside.
// FILE: lib/Lib.kt
package l
open class P(protected val prot: (Int) -> String)
// FILE: Main.kt
import l.*
fun a(p: P) = p.prot(1)
