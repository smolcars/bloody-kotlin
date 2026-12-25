// Which suspend functions of a library class return a Result boxed: those that override a generic
// one, not others of its name.
// FILE: lib/Lib.kt
package lib
interface Box<T> {
    suspend fun get(x: T): T
    suspend fun of(x: T): Any?
    suspend fun T.ext(): Any?
    suspend fun <A> with(x: A, y: T): Any?
}
class Ints : Box<Int> {
    override suspend fun get(x: Int) = x
    suspend fun get(x: String): Result<Int> = Result.success(x.length)
    suspend fun get(x: Int?): Result<Int> = Result.success(x ?: -1)
    override suspend fun of(x: Int): Result<Int> = Result.success(x)
    suspend fun of(x: Long): Result<Long> = Result.success(x)
    override suspend fun Int.ext(): Result<Int> = Result.success(this)
    suspend fun String.ext(): Result<String> = Result.success(this)
    override suspend fun <B> with(x: B, y: Int): Result<B> = Result.success(x)
    suspend fun <B> with(x: B, y: String): Result<B> = Result.success(x)
}
// The JVM keeps these apart from what they inherit by their mangled names alone.
@JvmInline value class Name(val text: String)
interface Repo<K> {
    suspend fun find(ids: List<K>): Any? = "all"
    suspend fun some(ids: List<K>): Any? = "some"
}
class Names : Repo<Int> {
    suspend fun find(ids: List<String>): Name = Name(ids[0])
    override suspend fun some(ids: List<Int>): Result<Int> = Result.success(ids.size)
}
class Nulls : Repo<Int> { suspend fun find(ids: List<Int?>): Name = Name("nulls") }
class Changes : Repo<Int> { suspend fun find(ids: MutableList<Int>): Name = Name("mutable") }
class Lists : Repo<Int> { suspend fun find(ids: List<List<Int>>): Result<Int> = Result.success(ids.size) }
abstract class Base { private suspend fun own(x: Int): Any? = x; suspend fun call() = own(1) }
class Sub : Base() { suspend fun own(x: Int): Result<Int> = Result.success(x + 1) }
// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
fun co(f: suspend () -> Any?) { f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrThrow()) }) }
fun main() {
    val n: Int? = null
    co { Ints().get(1) }
    co { Ints().get("four").getOrThrow() }
    co { Ints().get(n).getOrThrow() }
    co { Ints().of(2).getOrThrow() }
    co { Ints().of(3L).getOrThrow() }
    co { with(Ints()) { 4.ext().getOrThrow() } }
    co { with(Ints()) { "five".ext().getOrThrow() } }
    co { Ints().with('6', 0).getOrThrow() }
    co { Ints().with('7', "").getOrThrow() }
    co { Sub().own(7).getOrThrow() }
    co { Sub().call() }
    co { Names().find(listOf("eleven")).text }
    co { Nulls().find(listOf(n)).text }
    co { Changes().find(mutableListOf(1)).text }
    co { Lists().find(listOf(listOf(1))).getOrThrow() }
    co { Names().find(listOf(1)) }
    co { Names().some(listOf(1, 2)).getOrThrow() }
    co { (Names() as Repo<Int>).some(listOf(1)) }
    val b: Box<Int> = Ints()
    co { b.get(8) }
    co { b.of(9) }
    co { b.with(10, 0) }
    co { with(b) { 11.ext() } }
}
