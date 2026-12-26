// A lambda in the other branch doesn't choose the function that a reference
// names, nor does a reference to one of several functions.
// REJECT: overload resolution ambiguity for ::dup

// FILE: Main.kt
fun dup(i: Int) = "dup int"
fun dup(s: String) = "dup $s"

fun main(args: Array<String>) {
    println((if (args.size > 1) ::dup else { s: String -> "lambda $s" })("a"))
    println((if (args.size > 1) ::dup else ::dup)("a"))
}
