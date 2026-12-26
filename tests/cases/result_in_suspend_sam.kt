// PLUGIN: compose
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// Result reaches the lambda of a suspend SAM boxed.
interface Store { suspend fun count(): Flow<Result<Int>> }
class S(val r: Result<Int>) : Store { override suspend fun count() = flowOf(r) }
class VM(val s: Store) {
    val state = MutableStateFlow(0)
    suspend fun go(sc: CoroutineScope) {
        sc.launch { s.count().collect { c -> state.value = c.getOrThrow() } }.join()
        println(state.value)
        s.count().collect { c -> println(c.isSuccess); println(c) }
        s.count().collect { println(it.getOrNull()) }
        s.count().collect(object : FlowCollector<Result<Int>> { override suspend fun emit(value: Result<Int>) { println(value.getOrNull()) } })
        println(s.count().map { it.getOrThrow() + 1 }.toList())
        s.count().collect { c -> delay(1); println(c.getOrThrow() + 2) }
    }
}
fun interface Got<T> { fun got(t: T) }
fun <T> Got<T>.send(t: T) = got(t)
fun <T> take(t: T, g: Got<T>) = g.got(t)
fun interface GotR { fun got(t: Result<Int>) }
fun main() {
    runBlocking { VM(S(Result.success(5))).go(this); VM(S(Result.success(7))).go(this) }
    take(Result.success(3)) { println(it.getOrThrow()) }
    take(Result.success(3)) { r -> r.onSuccess { println(it + 1) } }
    Got<Result<Int>> { println(it.getOrThrow()) }.send(Result.success(9))
    GotR { println(it.getOrThrow()) }.got(Result.success(1))
    take(1.toUInt()) { println(it + 1u) }
}
