// REJECT: Main.kt:6:23: only 'const val' can be used
// An argument in a lambda, which is checked more than once.
annotation class Unread(val n: Int)
fun <T> run(f: () -> T, n: Int = 0): T = f()
fun <T> run(f: (Int) -> T): T = f(1)
val v = 1
val a = run { @Unread(v) class Local; Local() }

fun main() = println(a)
