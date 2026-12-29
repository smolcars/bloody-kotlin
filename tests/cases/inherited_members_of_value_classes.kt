// A class that inherits the members of an interface for a value class has a bridge to each of them for the members that they override, which have other names.
// CASE: interfaces of the program
// FILE: Main.kt
import kotlin.coroutines.*
@JvmInline value class V(val s: String)
@JvmInline value class A(val a: Any)
@JvmInline value class N(val s: String?)
interface Base<T, K> {
    fun p(x: T, y: K) = "B"
    fun with(x: T, y: V) = "Bw"
    fun made(x: T): T = x
    fun held(): T? = null
    var T.w: T get() = this; set(v) { println("Base sets $v") }
    var h: T? get() = null; set(v) { println("Base has $v") }
    suspend fun s(x: T): T = x
    fun d(x: T, y: Int = 1) = "Bd$y"
}
interface OfV<K> : Base<V, K> {
    override fun p(x: V, y: K) = "V"
    fun p(x: String, y: K) = "Vs"
    override fun with(x: V, y: V) = "Vw"
    override fun made(x: V): V = V("made")
    override fun held(): V? = V("held")
    override var V.w: V get() = V("w"); set(v) { println("V sets $v") }
    override var h: V? get() = V("h"); set(v) { println("V has $v") }
    override suspend fun s(x: V): V = V("s")
    override fun d(x: V, y: Int) = "Vd$y"
}
interface OfA<K> : Base<A, K> {
    override fun p(x: A, y: K) = "A"
    override fun made(x: A): A = A("made")
    override fun held(): A? = A("held")
    override suspend fun s(x: A): A = A("s")
}
interface OfN<K> : Base<N?, K> {
    override fun p(x: N?, y: K) = "N"
    override fun made(x: N?): N? = N("made")
    override fun held(): N? = N(null)
}
interface OfR<K> : Base<Result<Int>, K> {
    override fun p(x: Result<Int>, y: K) = "R"
    override fun made(x: Result<Int>): Result<Int> = Result.success(5)
    override fun held(): Result<Int>? = Result.success(6)
}
interface OfU : Base<UInt, UInt> {
    override fun p(x: UInt, y: UInt) = "U"
    override fun made(x: UInt): UInt = 7u
    override fun held(): UInt? = 8u
    override suspend fun s(x: UInt): UInt = 9u
}
open class S<T, K> : Base<T, K>
abstract class Half : Base<V, Int> { abstract override fun p(x: V, y: Int): String }
interface J<T, K> : Base<T, K>
class V1 : S<V, Int>(), OfV<Int>
class V2 : J<V, Int>, OfV<Int>
class V3 : OfV<Int>, J<V, Int>
class V4 : Half(), OfV<Int> { override fun p(x: V, y: Int) = super<OfV>.p(x, y) + "4" }
class A1 : S<A, Int>(), OfA<Int>
class A2 : J<A, Int>, OfA<Int>
class N1 : S<N?, Int>(), OfN<Int>
class N2 : J<N?, Int>, OfN<Int>
class R1 : S<Result<Int>, Int>(), OfR<Int>
class R2 : J<Result<Int>, Int>, OfR<Int>
class U1 : S<UInt, UInt>(), OfU
class U2 : J<UInt, UInt>, OfU
fun <T, K> all(b: Base<T, K>, x: T, y: K) = with(b) {
    x.w = x; h = x
    said({ p(x, y) }, { with(x, V("")) }, { made(x) }, { held() }, { x.w }, { h }, { d(x) }, { d(x, 2) })
    val block: suspend () -> T = { s(x) }
    block.startCoroutine(Continuation(EmptyCoroutineContext) { said({ it.getOrThrow() }) })
}
fun main() {
    for (c in listOf<Base<V, Int>>(V1(), V2(), V3(), V4())) all(c, V("x"), 1)
    for (c in listOf<Base<A, Int>>(A1(), A2())) all(c, A("x"), 1)
    for (c in listOf<Base<N?, Int>>(N1(), N2())) { all(c, N("x"), 1); all(c, null, 1) }
    for (c in listOf<Base<Result<Int>, Int>>(R1(), R2())) all(c, Result.success(1), 1)
    for (c in listOf<Base<UInt, UInt>>(U1(), U2())) all(c, 1u, 2u)
    for (c in listOf<OfV<Int>>(V1(), V2(), V3(), V4())) with(c) { said({ p(V(""), 1) }, { p("", 1) }, { made(V("")) }, { held() }, { V("").w }, { h }, { d(V("")) }) }
    for (c in listOf<OfA<Int>>(A1(), A2())) with(c) { said({ p(A(""), 1) }, { made(A("")) }, { held() }) }
    with(U1()) { said({ p(1u, 2u) }, { made(1u) }, { held() }) }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: interfaces of a library
// FILE: lib/Lib.kt
package lib
import kotlin.coroutines.*
@JvmInline value class V(val s: String)
@JvmInline value class A(val a: Any)
@JvmInline value class N(val s: String?)
interface Base<T, K> {
    fun p(x: T, y: K) = "B"
    fun with(x: T, y: V) = "Bw"
    fun made(x: T): T = x
    fun held(): T? = null
    var T.w: T get() = this; set(v) { println("Base sets $v") }
    var h: T? get() = null; set(v) { println("Base has $v") }
    suspend fun s(x: T): T = x
    fun d(x: T, y: Int = 1) = "Bd$y"
}
interface OfV<K> : Base<V, K> {
    override fun p(x: V, y: K) = "V"
    fun p(x: String, y: K) = "Vs"
    override fun with(x: V, y: V) = "Vw"
    override fun made(x: V): V = V("made")
    override fun held(): V? = V("held")
    override var V.w: V get() = V("w"); set(v) { println("V sets $v") }
    override var h: V? get() = V("h"); set(v) { println("V has $v") }
    override suspend fun s(x: V): V = V("s")
    override fun d(x: V, y: Int) = "Vd$y"
}
interface OfA<K> : Base<A, K> {
    override fun p(x: A, y: K) = "A"
    override fun made(x: A): A = A("made")
    override fun held(): A? = A("held")
    override suspend fun s(x: A): A = A("s")
}
interface OfN<K> : Base<N?, K> {
    override fun p(x: N?, y: K) = "N"
    override fun made(x: N?): N? = N("made")
    override fun held(): N? = N(null)
}
interface OfR<K> : Base<Result<Int>, K> {
    override fun p(x: Result<Int>, y: K) = "R"
    override fun made(x: Result<Int>): Result<Int> = Result.success(5)
    override fun held(): Result<Int>? = Result.success(6)
}
interface OfU : Base<UInt, UInt> {
    override fun p(x: UInt, y: UInt) = "U"
    override fun made(x: UInt): UInt = 7u
    override fun held(): UInt? = 8u
    override suspend fun s(x: UInt): UInt = 9u
}
open class S<T, K> : Base<T, K>
abstract class Half : Base<V, Int> { abstract override fun p(x: V, y: Int): String }
// FILE: Main.kt
import lib.*
import kotlin.coroutines.*
interface J<T, K> : Base<T, K>
class V1 : S<V, Int>(), OfV<Int>
class V2 : J<V, Int>, OfV<Int>
class V3 : OfV<Int>, J<V, Int>
class V4 : Half(), OfV<Int> { override fun p(x: V, y: Int) = super<OfV>.p(x, y) + "4" }
class A1 : S<A, Int>(), OfA<Int>
class A2 : J<A, Int>, OfA<Int>
class N1 : S<N?, Int>(), OfN<Int>
class N2 : J<N?, Int>, OfN<Int>
class R1 : S<Result<Int>, Int>(), OfR<Int>
class R2 : J<Result<Int>, Int>, OfR<Int>
class U1 : S<UInt, UInt>(), OfU
class U2 : J<UInt, UInt>, OfU
fun <T, K> all(b: Base<T, K>, x: T, y: K) = with(b) {
    x.w = x; h = x
    said({ p(x, y) }, { with(x, V("")) }, { made(x) }, { held() }, { x.w }, { h }, { d(x) }, { d(x, 2) })
    val block: suspend () -> T = { s(x) }
    block.startCoroutine(Continuation(EmptyCoroutineContext) { said({ it.getOrThrow() }) })
}
fun main() {
    for (c in listOf<Base<V, Int>>(V1(), V2(), V3(), V4())) all(c, V("x"), 1)
    for (c in listOf<Base<A, Int>>(A1(), A2())) all(c, A("x"), 1)
    for (c in listOf<Base<N?, Int>>(N1(), N2())) { all(c, N("x"), 1); all(c, null, 1) }
    for (c in listOf<Base<Result<Int>, Int>>(R1(), R2())) all(c, Result.success(1), 1)
    for (c in listOf<Base<UInt, UInt>>(U1(), U2())) all(c, 1u, 2u)
    for (c in listOf<OfV<Int>>(V1(), V2(), V3(), V4())) with(c) { said({ p(V(""), 1) }, { p("", 1) }, { made(V("")) }, { held() }, { V("").w }, { h }, { d(V("")) }) }
    for (c in listOf<OfA<Int>>(A1(), A2())) with(c) { said({ p(A(""), 1) }, { made(A("")) }, { held() }) }
    with(U1()) { said({ p(1u, 2u) }, { made(1u) }, { held() }) }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
