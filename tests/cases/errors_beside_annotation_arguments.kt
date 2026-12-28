// CASE: 1 enum class E { X }
// NAMES:
// ONLY OURS: Main.kt:3:5: warning: TYPE_ARGUMENTS_NOT_ALLOWED_WARNING
// ONLY JETBRAINS: Main.kt:4:15: VARIABLE_WITH_NO_TYPE_NO_INITIALIZER
enum class E { X }
annotation class A(val e: E)
@A(E<Int>.X) fun f() {}
fun g() { val y = }
// CASE: 2 enum class E { X }
// NAMES:
// ONLY OURS: Main.kt:3:5: warning: TYPE_ARGUMENTS_NOT_ALLOWED_WARNING
enum class E { X }
annotation class A(val e: E)
@A(E<Int>.X) fun f() {}
fun g(s: String) = s.(length)
// CASE: 3 enum class E { X }
// NAMES:
// ONLY OURS: Main.kt:4:5: warning: TYPE_ARGUMENTS_NOT_ALLOWED_WARNING
enum class E { X }
annotation class A(val e: E)
annotation class B(val s: String)
@A(E<Int>.X)
@B("${"\q"}")
fun f() {}
// CASE: 4 @Missing(
// NAMES:
// ONLY OURS: Main.kt:1:1: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:1:2: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:2:5: UNRESOLVED_REFERENCE
@Missing(
    __,
    "${"\q"}"
)
fun f() {}
// CASE: 5 @Missing(
// NAMES:
// ONLY OURS: Main.kt:1:1: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:1:2: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:2:5: UNRESOLVED_REFERENCE
@Missing(
    E<Int>.X, ::class
)
fun f() {}
// CASE: 6 @Missing(
// NAMES:
// ONLY OURS: Main.kt:1:1: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:1:2: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:2:5: UNRESOLVED_REFERENCE
@Missing(
    __, ::class
)
fun f() {}
// CASE: arguments of a refused annotation
// NAMES:
// ONLY OURS: Main.kt:3:14: FUNCTION_EXPECTED
// ONLY JETBRAINS: Main.kt:2:23: ANNOTATION_ARGUMENT_MUST_BE_CONST
// ONLY JETBRAINS: Main.kt:2:32: EXPRESSION_EXPECTED
// ONLY JETBRAINS: Main.kt:2:32: ILLEGAL_SELECTOR
// ONLY JETBRAINS: Main.kt:3:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:13: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY JETBRAINS: Main.kt:3:5: UNRESOLVED_REFERENCE
fun f() {
    @Suppress(names = missingA.class)
    missingB(1) { return 0 }
}
fun g() = 1 +
