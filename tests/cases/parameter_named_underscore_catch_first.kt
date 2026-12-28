// REJECT: unresolved reference: _
// The parameter of a `catch` has no name, even if it is `_` in backticks.
fun main() {
    try { error("thrown") } catch (`_`: Exception) { println(`_`) }
}
