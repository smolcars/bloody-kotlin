// A function with a result ends in a call whose contract says that it runs a lambda, which never ends. An exception that the called function catches gets to the end anyway.
// What the function returns then depends on its type.
// FILE: lib/Lib.kt
@file:OptIn(kotlin.contracts.ExperimentalContracts::class)
package lib
import kotlin.contracts.*
fun <T> caught(action: () -> T): T? { contract { callsInPlace(action, InvocationKind.EXACTLY_ONCE) }; try { return action() } catch (e: ArithmeticException) { return null } }
inline fun <T> caughtInline(action: () -> T): T? { contract { callsInPlace(action, InvocationKind.EXACTLY_ONCE) }; try { return action() } catch (e: ArithmeticException) { return null } }
inline fun <T> ofLibrary(tick: () -> Unit): T { caught { while (true) { tickOf(1) } } }
fun tickOf(n: Int) { println(1 / (n - 1)) }
// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
@JvmInline value class V(val v: String)
@JvmInline value class N(val v: String?)
@JvmInline value class A(val v: Any?)
@JvmInline value class L(val v: Long)
interface I { fun boxed(): Any; val p: Any }
interface G<T> { fun g(): T; suspend fun s(): T }
fun div() { tickOf(1) }
suspend fun waits() = suspendCoroutine<Unit> { it.resume(Unit) }
class E : I, G<V> {
    fun any(): Any? { caught { while (true) { div() } } }
    fun some(): Any { caught { while (true) { div() } } }
    fun <T> generic(): T { caught { while (true) { div() } } }
    fun <T : CharSequence> bounded(): T { caught { while (true) { div() } } }
    fun unitOrNull(): Unit? { caught { while (true) { div() } } }
    fun never(): Nothing { caught { while (true) { div() } } }
    fun neverOrNull(): Nothing? { caught { while (true) { div() } } }
    fun text(): String { caught { while (true) { div() } } }
    fun number(): Int? { caught { while (true) { div() } } }
    fun bool(): Boolean { caught { while (true) { div() } } }
    fun v(): V { caught { while (true) { div() } } }
    fun vn(): V? { caught { while (true) { div() } } }
    fun n(): N { caught { while (true) { div() } } }
    fun nn(): N? { caught { while (true) { div() } } }
    fun a(): A { caught { while (true) { div() } } }
    fun an(): A? { caught { while (true) { div() } } }
    fun l(): L { caught { while (true) { div() } } }
    fun ln(): L? { caught { while (true) { div() } } }
    fun u(): UInt { caught { while (true) { div() } } }
    fun un(): UInt? { caught { while (true) { div() } } }
    fun result(): Result<String> { caught { while (true) { div() } } }
    fun resultOrNull(): Result<String>? { caught { while (true) { div() } } }
    override fun boxed(): String { caught { while (true) { div() } } }
    override fun g(): V { caught { while (true) { div() } } }
    override val p: Any get() { caught { while (true) { div() } } }
    fun localAny(): Any? { fun f(): Any? { caught { while (true) { div() } } }; return f() }
    fun localV(): Any? { fun f(): V { caught { while (true) { div() } } }; return f() }
    fun inlined(): Any? { caughtInline { while (true) { div() } } }
    fun inlinedText(): String? { caughtInline { while (true) { div() } } }
    suspend fun waitsV(): V { waits(); caught { while (true) { div() } } }
    suspend fun waitsVAtOnce(): V { caught { while (true) { div() } } }
    suspend fun waitsA(): A { waits(); caught { while (true) { div() } } }
    suspend fun waitsU(): UInt { waits(); caught { while (true) { div() } } }
    suspend fun waitsResult(): Result<String> { waits(); caught { while (true) { div() } } }
    suspend fun waitsText(): String { waits(); caught { while (true) { div() } } }
    override suspend fun s(): V { waits(); caught { while (true) { div() } } }
    suspend fun localWaitsV(): Any? { suspend fun f(): V { waits(); caught { while (true) { div() } } }; return f() }
}
inline fun ownAny(): Any? { caught { while (true) { div() } } }
inline fun <T> ownT(): T { caught { while (true) { div() } } }
inline fun ownText(): String { caught { while (true) { div() } } }
inline fun ownV(): V { caught { while (true) { div() } } }
inline fun ownVn(): V? { caught { while (true) { div() } } }
inline fun ownA(): A { caught { while (true) { div() } } }
inline fun ownU(): UInt { caught { while (true) { div() } } }
inline fun ownL(): L { caught { while (true) { div() } } }
inline fun ownResult(): Result<String> { caught { while (true) { div() } } }
inline fun ownUnitOrNull(): Unit? { caught { while (true) { div() } } }
inline fun ownNever(): Nothing { caught { while (true) { div() } } }
inline fun early(c: Boolean): Long { if (c) return 5; caught { while (true) { div() } } }
inline fun earlyText(c: Boolean): String { if (c) return "5"; caught { while (true) { div() } } }
inline fun earlyAny(c: Boolean): Any { if (c) return "5"; caught { while (true) { div() } } }
inline fun omitted(c: Boolean = false): Any { if (c) return "5"; caught { while (true) { div() } } }
inline val getter: Any get() { caught { while (true) { div() } } }
suspend inline fun suspendsV(): V { waits(); caught { while (true) { div() } } }
suspend inline fun suspendsAny(): Any? { waits(); caught { while (true) { div() } } }
suspend inline fun suspendsText(): String { waits(); caught { while (true) { div() } } }
suspend inline fun suspendsLong(): Long { waits(); caught { while (true) { div() } } }
suspend inline fun suspendsU(): UInt { waits(); caught { while (true) { div() } } }
suspend fun textOf(): Int { val s: String = suspendsText(); return s.length }
suspend fun longOf(): String { val n: Long = suspendsLong(); return "${n + 1}" }
suspend fun unsignedOf(): String { val n: UInt = suspendsU(); return "${n + 1u}" }
fun show(name: String, f: () -> Any?) = println("$name: ${try { f() } catch (e: Throwable) { e::class.simpleName }}")
fun run(f: suspend () -> Any?): Any? { var r: Result<Any?>? = null; f.startCoroutine(Continuation(EmptyCoroutineContext) { r = it }); return r!!.getOrThrow() }
fun main() {
    val e = E()
    show("any") { e.any() }; show("some") { e.some() }; show("generic") { e.generic<Any?>() }; show("genericText") { e.generic<String?>() }; show("bounded") { e.bounded<String>() }
    show("unitOrNull") { e.unitOrNull() }; show("never") { e.never() }; show("neverOrNull") { e.neverOrNull() }; show("text") { e.text() }; show("number") { e.number() }; show("bool") { e.bool() }
    show("v") { e.v() }; show("vn") { e.vn() }; show("n") { e.n() }; show("nn") { e.nn() }; show("a") { e.a() }; show("an") { e.an() }; show("l") { e.l() }; show("ln") { e.ln() }
    show("u") { e.u() }; show("un") { e.un() }; show("result") { e.result() }; show("resultOrNull") { e.resultOrNull() }
    show("boxed") { (e as I).boxed() }; show("g") { (e as G<V>).g() }; show("p") { (e as I).p }; show("localAny") { e.localAny() }; show("localV") { e.localV() }
    show("inlined") { e.inlined() }; show("inlinedText") { e.inlinedText() }
    show("ownAny") { ownAny() }; show("ownT") { ownT<Any?>() }; show("ownTText") { ownT<String?>() }; show("ownText") { ownText() }; show("ownV") { ownV() }; show("ownVn") { ownVn() }; show("ownA") { ownA() }
    show("ownU") { ownU() }; show("ownL") { ownL() }; show("ownResult") { ownResult() }; show("ownUnitOrNull") { ownUnitOrNull() }; show("ownNever") { ownNever() }
    show("early") { early(true) }; show("early2") { early(false) }; show("earlyText") { earlyText(true) }; show("earlyText2") { earlyText(false) }; show("earlyAny") { earlyAny(true) }; show("earlyAny2") { earlyAny(false) }
    show("omitted") { omitted() }; show("getter") { getter }; show("ofLibrary") { ofLibrary<Any?> { } }
    show("waitsV") { run { e.waitsV() } }; show("waitsVAtOnce") { run { e.waitsVAtOnce() } }; show("waitsA") { run { e.waitsA() } }; show("waitsU") { run { e.waitsU() } }
    show("waitsResult") { run { e.waitsResult() } }; show("waitsText") { run { e.waitsText() } }; show("s") { run { (e as G<V>).s() } }; show("localWaitsV") { run { e.localWaitsV() } }
    show("suspendsV") { run { suspendsV() } }; show("suspendsAny") { run { suspendsAny() } }; show("textOf") { run { textOf() } }; show("longOf") { run { longOf() } }; show("unsignedOf") { run { unsignedOf() } }
}
