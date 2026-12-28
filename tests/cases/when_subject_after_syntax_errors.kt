// OPTIONS: -Xrender-internal-diagnostic-names
// REJECT: [ILLEGAL_DECLARATION_IN_WHEN_SUBJECT]
// REJECT: [NO_ELSE_IN_WHEN]
// REJECT: [SYNTAX]
// REJECT: [UNRESOLVED_REFERENCE]
// REJECT: [INITIALIZER_REQUIRED_FOR_DESTRUCTURING_DECLARATION]
fun foo() {
    when (val local: List<String> field = mutableListOf()) {
        else -> "2"
    }
    val (a, b)
}
