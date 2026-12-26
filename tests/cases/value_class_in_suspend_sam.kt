// PLUGIN: compose
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// Value classes over any type reach the lambda of a suspend SAM boxed.
@JvmInline value class Bx(val a: Any)
@JvmInline value class Bn(val a: Any?)
@JvmInline value class G<T>(val a: T)
@JvmInline value class St(val s: String)
fun interface R1 { suspend fun f(r: Result<Int>): Int }
fun interface R2<T, U> { suspend fun T.f(r: U): String }
fun interface R3 : FlowCollector<Result<String>>
fun interface R4 : FlowCollector<Result<String>> { override suspend fun emit(value: Result<String>) }
inline fun <T> Flow<T>.each(crossinline f: suspend (T) -> Unit) = FlowCollector<T> { f(it); delay(1); f(it) }
suspend fun <T> Flow<T>.via(c: FlowCollector<T>) = collect(c)
fun main() = runBlocking {
    flowOf(Bx(1)).collect { c -> println(c); println(c.a) }
    flowOf(Bx(1)).collect { c -> delay(1); println(c); println(c.a) }
    flowOf(Bn(null), Bn("x")).collect { c -> println(c); delay(1); println(c.a) }
    flowOf(G(1), G(2)).collect { c -> delay(1); println(c.a + 1) }
    flowOf(St("q")).collect { c -> delay(1); println(c.s) }
    flowOf(Result.success(1), null).collect { c -> println(c?.getOrNull()); delay(1); println(c) }
    println(with(R1 { r -> delay(1); r.getOrThrow() + 1 }) { f(Result.success(4)) })
    with(R2<Result<Int>, Result<String>> { r -> delay(1); "${getOrThrow()} ${r.getOrThrow()}" }) { println(Result.success(3).f(Result.success("k"))) }
    flowOf(Result.success("r3")).via(R3 { println(it.getOrThrow()) })
    flowOf(Result.success("r4")).via(R4 { delay(1); println(it.getOrThrow()) })
    val e = flowOf(Result.success(1)).each { println(it.getOrThrow()) }
    e.emit(Result.success(6))
    flowOf(Result.success(1)).via(flowOf(Result.success(1)).each { println(it) })
}
