// REJECT: Main.kt:5:16: Expecting an element
// No other part of the compiler reads this argument, but its syntax error has to be reported.
annotation class Unread(val n: Int)

fun f(): Int {
    @Unread(1 +) class Local
    return 1
}

fun main() = println(f())
