// NAMES:
// Nothing else is reported for a file with a syntax error.
// CASE: interface without a name
// FILE: Main.kt
interface {}
// CASE: class without a name
// FILE: Main.kt
class {}
// CASE: object without a name
// FILE: Main.kt
object {}
// CASE: parameter without a type
// ONLY JETBRAINS: Main.kt:2:9: VALUE_PARAMETER_WITHOUT_EXPLICIT_TYPE
// FILE: Main.kt
class C(val x)
// CASE: enum without class
// FILE: Main.kt
enum E { A }
// CASE: when without a name
// FILE: Main.kt
fun f(x: Any) = when (val = x) { else -> 1 }
// CASE: type argument with !!
// ONLY JETBRAINS: Main.kt:2:16: UNRESOLVED_REFERENCE
// FILE: Main.kt
val a: Bar<out P!!> = b
// CASE: brace too many
// FILE: Main.kt
fun f() = 1 }
