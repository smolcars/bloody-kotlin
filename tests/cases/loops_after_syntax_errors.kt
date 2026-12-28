// CASE: where an expression is expected
// NAMES:
fun foo2() = for (i in A()) {}
val s: String = for (i in 1..2) {}
fun foo3() = while ("") { x }
fun foo7() = 1 + for (i in 1..2) {}
class A
// CASE: without types
// NAMES:
fun test() {
    val (a, b) = unresolved
    for ((c, d) in unresolved2) {}
    for (i in ) {}
}
// CASE: with stray tokens
// OPTIONS: -Xrender-internal-diagnostic-names
// REJECT: [ITERATOR_AMBIGUITY]
// REJECT: [SYNTAX]
// REJECT: [EXPRESSION_EXPECTED]
// REJECT: [TYPE_INFERENCE_ONLY_INPUT_TYPES_ERROR]
fun test(str: String) {
    for ((var index, var value) in str.withIndex()) {}
    for ((a, b x) {}
    for ((var e) in listOf(1)) {}
}
// CASE: without a body
// NAMES:
fun test(x: Int) {
    for ((a, b) in x)
}
