// The messages of error() and its like can have inlined code that catches exceptions, or jump.
import kotlin.coroutines.*
import kotlin.reflect.KProperty
fun name(n: Int): String = if (n > 1) throw IllegalArgumentException("$n") else "one"
fun fail(n: Int): Nothing = error("Unknown: ${runCatching { name(n) }.getOrDefault("$n")}")
fun checked(n: Int): String { check(n < 0) { "check ${runCatching { name(n) }.getOrDefault("$n")}" }; return "ok" }
fun required(n: Int): String { require(n < 0) { runCatching { name(n) }.getOrElse { it.message } ?: "none" }; return "ok" }
fun present(s: String?, n: Int): String = checkNotNull(s) { "null ${runCatching { name(n) }.isSuccess}" }
fun given(s: String?, n: Int): String = requireNotNull(s) { try { name(n) } catch (e: IllegalArgumentException) { "bad ${e.message}" } finally { println("finally") } }
fun todo(n: Int): Nothing = TODO("later ${runCatching { name(n) }.getOrNull()}")
fun thrown(n: Int): Nothing = throw IllegalStateException("thrown ${runCatching { name(n) }.getOrNull()}", runCatching { name(n) }.exceptionOrNull())
inline fun <T> take(b: () -> T): T = try { b() } finally { println("taken") }
fun leaves(n: Int): String { error(take { if (n == 1) return "left"; "stayed $n" }) }
fun loops(n: Int): String { for (i in 0..2) { try { error(take { if (i < n) continue; if (n == 0) break; "loop $i" }) } finally { println("i=$i") } }; return "end" }
fun nested(n: Int): Nothing = error(listOf(1, 2).map { x -> try { name(n) + error("inner $x") } catch (e: IllegalStateException) { e.message } })
class Text { inline operator fun getValue(owner: Any?, p: KProperty<*>): String = try { p.name } finally { println("read") } }
class Holder { val held by Text() }
inline val String.twice: String get() = try { this + this } finally { println("twice") }
suspend fun pause(n: Int): Int = n
class Written(var text: String) {
    operator fun getValue(owner: Any?, p: KProperty<*>): String = text
    inline operator fun setValue(owner: Any?, p: KProperty<*>, value: String) { try { text = value } finally { println("written") } }
}
inline fun writes(w: Written): String { var local by w; local += "ok"; return local }
fun written(w: Written): Nothing = error(writes(w))
fun property(): Nothing { val local by Text(); error(local) }
fun member(h: Holder): Nothing = error(h.held)
suspend fun afterPause(n: Int): Nothing { val local by Text(); pause(n); error(local) }
suspend fun getter(n: Int): Nothing { val t = "$n"; pause(n); error(t.twice) }

fun show(b: () -> Any?) { println(try { b() } catch (e: Throwable) { "${e::class.simpleName} ${e.message} ${e.cause?.message}" }) }
fun start(b: suspend () -> Unit) = show { b.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() }) }
fun main() {
    show { property() }; show { written(Written("w")) }; show { member(Holder()) }; start { afterPause(1) }; start { getter(2) }
    for (n in 0..3) {
        show { fail(n) }; show { checked(n) }; show { required(n) }; show { present(null, n) }; show { given(null, n) }
        show { todo(n) }; show { thrown(n) }; show { leaves(n) }; show { loops(n) }; show { nested(n) }
    }
}
