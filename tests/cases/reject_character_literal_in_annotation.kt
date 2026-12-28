// REJECT: Main.kt:4:8: too many characters in a character literal
// The argument is one wrong literal, not a character that isn't closed and a name after it.
annotation class A(val c: Char)

@A(c = 'ab') fun f() {}

fun main() = f()
