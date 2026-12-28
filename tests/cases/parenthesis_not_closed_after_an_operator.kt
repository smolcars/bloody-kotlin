// REJECT: Expecting ')'
// OTHER LINES: the parsers go on in different places after the error
// A parenthesis that isn't closed after an operator, beside a file that only has a warning.
// FILE: Fine.kt
fun f(s: String) = s?.length
// FILE: Lost.kt
fun g(): Int {
    var y = 1
        1 +
    y += (1 +
    return y
}
