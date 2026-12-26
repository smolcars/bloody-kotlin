// String's uppercase() has an overload that takes a Locale, as lowercase,
// toInt and toCharArray have others: without an expected function type a
// reference is ambiguous.
// REJECT: overload resolution ambiguity for String::uppercase
// FILE: Main.kt
fun main() {
    val upper = String::uppercase
    println(upper("a"))
}
