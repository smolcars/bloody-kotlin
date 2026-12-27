// REJECT: Expecting ')'
// Operators without a right side in the middle of a function, beside a file that only has a warning.
// FILE: Fine.kt
fun f(s: String) = s?.length
// FILE: Lost.kt
fun g(): Int {
    var y = 1
        1 +
    y += (1 +
    return y
}
