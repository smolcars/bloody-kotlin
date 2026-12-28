// REJECT: null cannot be a value of a non-null type 'Any'
// error takes an Any, though its call never returns.

fun fail(): Nothing = error(null)

fun main() {
    fail()
}
