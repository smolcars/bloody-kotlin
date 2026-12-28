// FILE: lib/Lib.kt
package lib

// A jump out of the lambda runs finally blocks inside other trys of the function, which still protect them.
var bad = 0
fun close(name: String) { println(name); if (bad > 0) { bad--; throw IllegalStateException("bad $name") } }
inline fun <T> nested(block: () -> T): T? = try { try { block() } finally { close("in") } } catch (e: IllegalStateException) { println("caught ${e.message}"); null } finally { println("out") }
inline fun <T> three(block: () -> T): T { try { try { try { return block() } finally { close("1") } } finally { close("2") } } finally { close("3") } }
inline fun <reified E : Throwable, T> typed(other: T, block: () -> T): T { try { try { return block() } finally { close("typed") } } catch (e: E) { return other } }
inline fun <T> beside(block: () -> T): T? { val r = try { try { block() } finally { close("beside") } } catch (e: IllegalArgumentException) { null }; try { close("after") } catch (e: IllegalStateException) { println(e.message) }; return r }
inline fun <T> own(block: () -> T): T = try { try { block() } finally { try { close("own") } finally { close("last") } } } catch (e: IllegalStateException) { println("own caught ${e.message}"); throw IllegalArgumentException(e) }
inline fun <T> twice(block: () -> T): T? = nested { nested(block) }
inline fun <reified E : Throwable> cleanup(block: () -> Unit, end: () -> Unit) { try { block() } finally { try { try { end() } finally { close("end") } } catch (e: E) { println("cleanup caught ${e.message}") } } }
class Resource(val name: String) { var closed = false; fun close() { check(!closed) { "twice $name" }; println("close $name"); closed = true } }
inline fun closing(block: () -> Unit, end: () -> Unit) { val r = Resource("r"); val q = Resource("q"); try { try { try { try { block() } finally { end() } } finally { r.close() } } finally { q.close() } } catch (e: IllegalStateException) { println("closing caught ${e.message}") } }
inline fun again(block: () -> Unit, end: () -> Unit, last: () -> Unit) { val r = Resource("again"); try { try { block() } finally { try { end() } finally { last() } } } finally { r.close() } }
// FILE: Main.kt
package app

import lib.*

fun attempt(count: Int, block: () -> Any?) { bad = count; println(try { block() } catch (e: Exception) { "thrown ${e.message}" }) }
fun early(): String { val r = nested { if (bad >= 0) return "early"; "x" }; return "late $r" }
fun wide(x: Long): Any { val r = three { if (x == 1L) return x * 2; if (x == 2L) return 2.5; x }; return "end $r" }
fun loop(): String { var s = ""; for (i in 0..3) { val r = nested { if (i == 1) continue; if (i == 3) break; "r$i" }; s += r }; return s }
fun state(): String = "<" + typed<IllegalStateException, String>("other") { return "state" } + ">"
fun argument(): String = "<" + typed<IllegalArgumentException, String>("other") { return "argument" } + ">"
fun besides(x: Int): String = "a" + x + beside { if (x == 1) return "b"; x }
fun owns(x: Int): Int { own { if (x == 1) return 1 }; return 2 }
fun both(x: Int): String { val r = twice { if (x == 1) return "both"; "$x" }; return "r $r" }
fun mixed(x: Int): String { try { val r = nested { three { if (x == 1) return "mixed"; x } }; return "m $r" } catch (e: IllegalStateException) { return "m caught" } finally { println("m finally") } }
fun ends(x: Int): String { cleanup<IllegalStateException>({ if (x > 0) return "block" }) { if (x > 1) return "end" }; return "ends" }
fun others(x: Int): String { cleanup<IllegalArgumentException>({ if (x > 0) return "block" }) { if (x > 1) return "end" }; return "others" }

fun closes(x: Int): String { closing({ if (x > 0) return "block" }) { if (x > 1) return "end" }; return "closes" }
fun jumps(x: Int): String { var s = ""; for (i in 0..2) { closing({ if (i < x) continue }) { if (i == 1) break; s += i }; s += "-" }; return s }
fun agains(x: Int): String { again({ if (x > 0) return "block" }, { if (x > 1) return "end" }) { if (x > 2) return "last" }; return "agains" }
fun inside(x: Int): String { closing({ closing({ if (x > 0) return "inner" }) { if (x > 1) return "inner end" } }) { if (x > 2) return "outer end" }; return "inside" }

fun main() {
    for (x in 0..3) { println(closes(x)); println(jumps(x)); println(agains(x)); println(inside(x)) }
    for (count in 0..4) {
        attempt(count) { early() }
        for (x in 1L..3L) attempt(count) { wide(x) }
        attempt(count) { loop() }
        attempt(count) { state() }
        attempt(count) { argument() }
        for (x in 1..2) { attempt(count) { besides(x) }; attempt(count) { owns(x) }; attempt(count) { both(x) }; attempt(count) { mixed(x) } }
        for (x in 0..2) { attempt(count) { ends(x) }; attempt(count) { others(x) } }
    }
}
