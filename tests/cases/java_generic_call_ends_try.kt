// FILE: Fails.java
public class Fails {
    public static <V> V fail() { throw new IllegalStateException("failed"); }
    public static <V> V nothing() { return null; }
}
// FILE: Main.kt
inline fun <reified T> give(): T? { println(T::class.java.name); return null }

fun lastOfTry() {
    try {
        println("run")
        Fails.fail()
    } catch (e: IllegalStateException) {
        println(e.message)
    }
}

fun lastOfCatch() {
    try {
        if (System.nanoTime() != 0L) error("thrown")
    } catch (e: IllegalStateException) {
        Fails.nothing()
    } finally {
        println("finally")
    }
}

fun nested(c: Boolean) {
    try {
        try { Fails.fail() } catch (e: IllegalStateException) { if (c) println("a") else Fails.nothing() }
        when { !c -> Fails.nothing(); else -> 1 }
    } catch (e: IllegalStateException) {
        throw e
    }
}

fun reified(c: Boolean) {
    try { give() } catch (e: Exception) { println() }
    try { give() } catch (e: Exception) { 1 }
    try { give() } catch (e: Exception) { if (c) "a" else "b" }
    try { give() } catch (e: Exception) { throw e }
    val used = try { give() } catch (e: Exception) { println() }
    println(used)
}

fun statements(c: Int, xs: MutableList<String>) {
    if (c == 0) Fails.nothing() else println("else")
    if (c == 0) { println("then"); Fails.nothing() } else if (c == 1) println("one")
    if (c == 0) Fails.nothing() else xs += "a"
    when (c) { 0 -> Fails.nothing(); 1 -> println("when") }
}

// The other branches make V a non-null type, whose value is checked.
fun checked(n: Int) {
    try {
        when (n) {
            0 -> try { Fails.nothing() } catch (e: IllegalStateException) { throw e }
            1 -> try { error("x") } catch (e: IllegalStateException) { Fails.nothing() }
            2 -> try { Fails.nothing() } catch (e: IllegalStateException) { 1 }
            3 -> try { Fails.nothing() } catch (e: IllegalStateException) { "s" }
            4 -> { if (n == 4) Fails.nothing() else throw Exception() }
            5 -> { if (n == 5) Fails.nothing() else 1 }
            6 -> { val x = if (n == 6) Fails.nothing() else "s"; println(x) }
            7 -> { val x = when (n) { 7 -> { println("block"); Fails.nothing() }; else -> "s" }; println(x) }
            8 -> { val x = try { Fails.nothing() } catch (e: IllegalStateException) { "s" }; println(x) }
            9 -> { val x = if (n == 9) Fails.nothing<String>() else "s"; println(x) }
        }
        println("$n is not checked")
    } catch (e: NullPointerException) {
        println("$n is null")
    }
}

fun main() {
    lastOfTry()
    lastOfCatch()
    nested(true)
    listOf(1).forEach { try { Fails.fail() } catch (e: IllegalStateException) { println(it) } }
    reified(true)
    statements(0, mutableListOf())
    statements(1, mutableListOf())
    for (n in 0..9) checked(n)
}
