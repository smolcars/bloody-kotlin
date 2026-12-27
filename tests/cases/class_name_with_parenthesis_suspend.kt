// Suspend functions that take or return a class with a `)` in its name.
import kotlin.coroutines.*
import kotlin.coroutines.intrinsics.*

class `A)J`(val v: Int)
var waiting: Continuation<Unit>? = null
suspend fun pause() = suspendCoroutineUninterceptedOrReturn<Unit> { waiting = it; COROUTINE_SUSPENDED }

suspend fun next(a: `A)J`, l: Long): `A)J` { pause(); return `A)J`(a.v + l.toInt()) }
suspend fun sum(a: `A)J`, l: Long): Long {
    val b = next(a, l)
    val c = next(b, l + 1)
    return a.v + b.v + c.v + l
}
suspend fun tail(a: `A)J`, l: Long): `A)J` = next(a, l)
suspend fun number(a: `A)J`, l: Long = 4L): Long { pause(); return a.v + l }
suspend inline fun <T> around(a: `A)J`, crossinline body: suspend (`A)J`, Long) -> T): T { pause(); return body(next(a, 1L), 2L) }

interface Source { suspend fun read(a: `A)J`, l: Long = 6L): `A)J`; suspend fun size(a: `A)J`): Int = a.v }
open class Disk : Source {
    override suspend fun read(a: `A)J`, l: Long): `A)J` { pause(); return next(a, l) }
    private suspend fun secret(a: `A)J`): Long { pause(); return a.v * 100L }
    fun reveal(a: `A)J`): suspend () -> Long = { secret(a) }
}
class Cache(val under: Source) : Source by under { override suspend fun size(a: `A)J`): Int = under.size(a) + 1 }
class Fast : Disk() { override suspend fun read(a: `A)J`, l: Long): `A)J` = super.read(a, l + 1) }
fun interface Step { suspend fun run(a: `A)J`, l: Long): Long }

fun <T> run(block: suspend () -> T) {
    block.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrThrow().let { v -> if (v is `A)J`) "A${v.v}" else v }) })
    while (waiting != null) { val w = waiting!!; waiting = null; w.resume(Unit) }
}

fun main() {
    val a = `A)J`(3)
    run { next(a, 2L) }
    run { sum(a, 2L) }
    run { tail(a, 5L) }
    run { number(a) }
    run { number(a, 1L) }
    run { around(a) { b, l -> pause(); b.v * l } }
    run { Disk().read(a) }
    run { Disk().size(a) }
    run { Disk().reveal(a)() }
    run { Cache(Disk()).size(a) }
    run { Cache(Fast()).read(a) }
    val f: suspend (`A)J`, Long) -> `A)J` = ::next
    run { f(a, 7L) }
    val g: suspend `A)J`.(Long) -> Long = { l -> pause(); v + l }
    run { a.g(8L) }
    run { Step { b, l -> pause(); b.v - l }.run(a, 1L) }
    suspend fun local(b: `A)J`, l: Long = 2L): Long { pause(); return b.v + l + a.v }
    run { local(a) }
}
