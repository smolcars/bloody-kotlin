// FILE: lib/Lib.kt
package lib

inline fun <T> f1(p: Int, block: (Int) -> T): T { try { return block(p) } finally {} }
inline fun <T> f2(p: Int, block: (Int) -> T): T { try { return block(1) } finally { val v = f1(0) {}; } }
// FILE: Main.kt
package app

import lib.*

// A finally block that a jump runs has a try of its own, from an inline function.
fun a(x: Int): String { f2(1) { if (x == 1) return "r$it"; it }; return "n" }
fun b(x: Int): Long { val l = 5L; f2(1) { if (x == 1) return l + it; it }; return l }
fun c(x: Int): String { var s = "" ; for (i in 0..3) { f2(i) { if (i == x) continue; if (i == 3) break; s += i } }; return s }
fun d(x: Int): String = "a" + f2(1) { if (x == 1) return "r$it"; it } + "b"
fun e(x: Int): String { try { f2(1) { if (x == 1) return "r$it"; if (x == 2) throw Exception("t"); it } } catch (e: Exception) { return "c" } finally { println("fin") }; return "n" }
fun f(x: Int): String { f2(1) { y -> f2(2) { if (x == 1) return "r$it"; y } }; return "n" }
fun g(x: Int) { f2(1) { if (x == 1) return; it }; println("g") }

fun main() { for (x in 0..2) { println(a(x)); println(b(x)); println(c(x)); println(d(x)); println(e(x)); println(f(x)); g(x) } }
