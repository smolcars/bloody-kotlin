// FILE: lib/Lib.kt
package lib

import kotlin.reflect.typeOf

// The finally block that the jump runs calls the lambda again that the jump is in. That is in an argument of a call
// that passes the library function's own lambda on.
var log = ""
inline fun outer(a: (Int) -> Int) { try { a(1) } finally { a(2) } }
inline fun take(x: Int, block: () -> Unit): Int { log += "take($x):"; block(); return x }
inline fun pub(early: Boolean, block: () -> Unit): Int { outer { v -> take(if (early && v == 1) return 42 else v, block) }; return 0 }
inline fun twice(early: Boolean, a: () -> Unit, b: (Int) -> Unit): Int { outer { v -> take(if (early && v == 1) return 7 else v) { b(v); a() } + take(v, a) }; return 1 }

// Each finally block has the type arguments of its own call.
inline fun <reified T> typed(v: Any?, block: () -> Unit) { try { block() } finally { log += "${v is T}:${typeOf<T>()} " } }
inline fun <reified T> made(v: Any?, block: () -> Unit) { try { block() } finally { log += object { fun check() = "${v is T}:${typeOf<T>()} " }.check() } }
// FILE: Main.kt
package app

import kotlin.coroutines.*
import lib.*

suspend fun next(s: String): String = suspendCoroutine { it.resume(s) }
suspend fun suspends(early: Boolean): Int { log = ""; return pub(early) { log += next("ok") + ";" } }
suspend fun both(early: Boolean): Int { log = ""; return twice(early, { log += next("a") }) { log += next("b$it") } }
fun types(p: Int): Int { log = ""; typed<Long?>(null) { typed<Int>(p) { if (p == 1) return 1; typed<List<String>?>(null) { if (p == 2) return 2 } } }; return 0 }
fun objects(p: Int): Int { log = ""; made<Long?>(null) { made<Int>(p) { if (p == 1) return 1; typed<String?>(null) { if (p == 2) return 2 } } }; return 0 }

fun main() {
    for (early in listOf(false, true)) {
        suspend { println("${suspends(early)} $log"); println("${both(early)} $log") }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    }
    for (p in 0..2) { println("${types(p)} $log"); println("${objects(p)} $log") }
}
