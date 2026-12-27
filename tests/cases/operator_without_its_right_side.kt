// REJECT: Lost.kt
// One file ends in the middle of an expression, and another one only has a warning.
// FILE: Fine.kt
fun f(s: String) = s?.length
// FILE: Lost.kt
fun g(): Int {
    var y = 1
        1 +
    y += (1 +
    return y
}
