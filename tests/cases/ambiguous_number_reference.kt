// A number's compareTo has an overload for each type of number.
// REJECT: overload resolution ambiguity for Int::compareTo
// OTHER LINES: JetBrains' also finds the variable of the ambiguous reference unresolved
// FILE: Main.kt
fun main() {
    val compare = Int::compareTo
    println(compare(1, 2))
}
