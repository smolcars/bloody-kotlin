// CASE: where an expression is expected
// NAMES:
// ONLY OURS: Main.kt:1:25: ITERATOR_MISSING
// ONLY OURS: Main.kt:4:18: NONE_APPLICABLE
// ONLY JETBRAINS: Main.kt:1:24: ITERATOR_MISSING
// ONLY JETBRAINS: Main.kt:4:16: NONE_APPLICABLE
fun foo2() = for (i in A()) {}
val s: String = for (i in 1..2) {}
fun foo3() = while ("") { x }
fun foo7() = 1 + for (i in 1..2) {}
class A
// CASE: without types
// NAMES:
// ONLY OURS: Main.kt:3:5: COMPONENT_FUNCTION_AMBIGUITY
// ONLY OURS: Main.kt:3:5: COMPONENT_FUNCTION_AMBIGUITY
// ONLY OURS: Main.kt:4:5: ITERATOR_AMBIGUITY
// ONLY JETBRAINS: Main.kt:3:20: COMPONENT_FUNCTION_AMBIGUITY
// ONLY JETBRAINS: Main.kt:3:20: COMPONENT_FUNCTION_AMBIGUITY
// ONLY JETBRAINS: Main.kt:4:15: ITERATOR_AMBIGUITY
fun test() {
    val (a, b) = unresolved
    for ((c, d) in unresolved2) {}
    for (i in ) {}
}
// CASE: with stray tokens
// NAMES:
// ONLY OURS: Main.kt:2:53: warning: UNUSED_LAMBDA_EXPRESSION
// ONLY OURS: Main.kt:4:18: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:4:32: warning: UNUSED_LAMBDA_EXPRESSION
fun test(str: String) {
    for ((var index, var value) in str.withIndex()) {}
    for ((a, b x) {}
    for ((var e) in listOf(1)) {}
}
// CASE: without a body
// NAMES:
// ONLY OURS: Main.kt:2:5: COMPONENT_FUNCTION_AMBIGUITY
// ONLY OURS: Main.kt:2:5: COMPONENT_FUNCTION_AMBIGUITY
// ONLY JETBRAINS: Main.kt:2:20: COMPONENT_FUNCTION_AMBIGUITY
// ONLY JETBRAINS: Main.kt:2:20: COMPONENT_FUNCTION_AMBIGUITY
fun test(x: Int) {
    for ((a, b) in x)
}
