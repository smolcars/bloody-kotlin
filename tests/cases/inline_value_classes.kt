// CASE: refused
// NAMES:
// ONLY OURS: Main.kt:10:14: FORBIDDEN_VARARG_PARAMETER_TYPE
// ONLY OURS: Main.kt:3:14: INLINE_CLASS_CONSTRUCTOR_WRONG_PARAMETERS_SIZE
// ONLY OURS: Main.kt:4:23: ABSENCE_OF_PRIMARY_CONSTRUCTOR_FOR_VALUE_CLASS
// ONLY OURS: Main.kt:4:23: VALUE_CLASS_NOT_FINAL
// ONLY OURS: Main.kt:7:12: warning: INLINE_CLASS_DEPRECATED
// ONLY OURS: Main.kt:9:14: FORBIDDEN_VARARG_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:10:7: FORBIDDEN_VARARG_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:21: INLINE_CLASS_CONSTRUCTOR_WRONG_PARAMETERS_SIZE
// ONLY JETBRAINS: Main.kt:4:10: ABSENCE_OF_PRIMARY_CONSTRUCTOR_FOR_VALUE_CLASS
// ONLY JETBRAINS: Main.kt:4:1: VALUE_CLASS_NOT_FINAL
// ONLY JETBRAINS: Main.kt:9:7: FORBIDDEN_VARARG_PARAMETER_TYPE
inline value class A(val x: Int)
value inline class B(val x: String)
inline value class C(val x: Int, val y: String)
abstract inline value class D
inline value object E
@JvmInline inline value class New(val x: Int)
@JvmInline inline class Old(val x: Int)
value class NoAnnotation(val x: Int)
fun f(vararg xs: A) {}
fun g(vararg xs: B) {}
// CASE: deprecated
// MESSAGES: -Xrender-internal-diagnostic-names
inline class Old(val x: Int)
inline value class A(val x: Int)
value inline class B(val x: Int)
@JvmInline inline value class C(val x: Int)
