// A function with a result can end in a call whose contract says that it runs a lambda, if that never ends. Should the end be reached, it returns null, 0, or `Unit` if it suspends.
// FILE: lib/Lib.kt
@file:OptIn(kotlin.contracts.ExperimentalContracts::class)
package lib
import kotlin.contracts.*

inline fun <T> lock(l: Any, action: () -> T): T { contract { callsInPlace(action, InvocationKind.EXACTLY_ONCE) }; return synchronized(l, action) }
inline fun <T> plain(action: () -> T): T { contract { callsInPlace(action, InvocationKind.EXACTLY_ONCE) }; return action() }
inline fun <T> tried(action: () -> T): T { contract { callsInPlace(action, InvocationKind.EXACTLY_ONCE) }; try { return action() } finally { print("finally ") } }
inline fun <T> caught(action: () -> T): T? { contract { callsInPlace(action, InvocationKind.EXACTLY_ONCE) }; try { return action() } catch (e: ArithmeticException) { return null } }
inline fun <T> looped(action: () -> T): T { contract { callsInPlace(action, InvocationKind.EXACTLY_ONCE) }; val r = action(); for (i in 0..3) print(i); return r }
inline fun <T> free(action: () -> T): T = synchronized("", action)
fun <T> called(action: () -> T): T { contract { callsInPlace(action, InvocationKind.EXACTLY_ONCE) }; return action() }
/** Not true. */
fun <T> skipped(action: () -> T) { contract { callsInPlace(action, InvocationKind.EXACTLY_ONCE) } }
inline fun <T> endless(crossinline action: () -> T): String { called { while (true) { action() } } }
// FILE: Main.kt
@file:OptIn(kotlin.contracts.ExperimentalContracts::class)
import lib.*
import kotlin.contracts.*
import kotlin.coroutines.*

@JvmInline value class V(val v: String)
fun <T> here(action: () -> T): T { contract { callsInPlace(action, InvocationKind.EXACTLY_ONCE) }; return action() }
inline fun ownEnd(tick: () -> Unit): String { here { while (true) { throw IllegalStateException("own") } } }
inline fun ownLong(l: Any, tick: () -> Unit): Long { lock(l) { while (true) { tick() } } }
inline fun ownSkipped(tick: () -> Unit): Double { tick(); skipped { while (true) { } } }
suspend inline fun ownSuspends(tick: () -> Unit): String { waits(); tick(); here { while (true) { throw IllegalStateException("own") } } }
suspend fun waits() = suspendCoroutine<Unit> { it.resume(Unit) }
fun run(f: suspend () -> Any?): Any? { var r: Result<Any?>? = null; f.startCoroutine(Continuation(EmptyCoroutineContext) { r = it }); return r!!.getOrThrow() }

class Ends(private var n: Int = 0) {
    private fun tick() { if (n++ > 20) throw IllegalStateException("end") }
    // Not inlined
    fun text(): String { called { while (true) { tick() } } }
    fun long(): Long { here { while (true) { tick() } } }
    fun double(): Double { called { while (true) { tick() } } }
    fun nullable(): Int? { here { while (true) { tick() } } }
    fun nothing(): Nothing { here { while (true) { tick() } } }
    fun unit() { here { while (true) { tick() } } }
    fun value(): V { here { while (true) { tick() } } }
    fun unsigned(): UInt { called { while (true) { tick() } } }
    fun <T> generic(t: T): T { here { while (true) { tick() } } }
    fun omitted(a: Int = 1): String { here { while (true) { tick() } } }
    val getter: Long get() { here { while (true) { tick() } } }
    fun local(): String { fun g(): String { here { while (true) { tick() } } }; return g() }
    fun localLong(): Long { fun g(): Long { here { while (true) { tick() } } }; return g() }
    fun localNothing(): Any { fun g(): Nothing { called { while (true) { tick() } } }; g() }
    tailrec fun tail(a: Int): String { if (a > 0) return tail(a - 1); here { while (true) { tick() } } }
    suspend fun suspends(): String { here { while (true) { tick() } } }
    suspend fun suspendsLong(): Long { waits(); here { while (true) { tick() } } }
    fun branch(): String { if (n < 100) { here { while (true) { tick() } } } else { return "" } }
    fun branches(): Int { when { n < 100 -> { here { while (true) { tick() } } } else -> return 1 } }
    fun thrown(): String { called { throw IllegalStateException("thrown") } }
    // The end is reached.
    fun skippedText(): String? { skipped { while (true) { } } }
    fun skippedLong(): Long { skipped { while (true) { } } }
    fun skippedChar(): Char { skipped { while (true) { } } }
    fun skippedLocal(): Double { fun g(): Double { skipped { while (true) { } } }; return g() }
    suspend fun skippedSuspends(): String? { waits(); skipped { while (true) { } } }
    suspend fun skippedAtOnce(): Long? { skipped { while (true) { } } }
    suspend fun skippedLocalSuspends(): String? { suspend fun g(): String? { waits(); skipped { while (true) { } } }; return g() }
    // Inlined
    fun locked(): String { lock(this) { while (true) { if (n++ > 3) return "a$n" } } }
    fun lockedLong(): Long { lock(this) { while (true) { if (n++ > 3) return 5L } } }
    fun lockedUnit() { lock(this) { while (true) { if (n++ > 3) return } } }
    fun lockedEnd(): String { lock(this) { while (true) { tick() } } }
    fun lockedValue(): Any { val x = lock(this) { while (true) { if (n++ > 3) return "a$n" } }; return x }
    fun lockedReturn(): Any { return lock(this) { while (true) { if (n++ > 3) return "a$n" } } }
    fun lockedReturns(): String { lock(this) { return "r" } }
    fun lockedThrows(): String { lock(this) { throw IllegalStateException("thrown") } }
    fun plain(): String { plain { while (true) { if (n++ > 3) return "a$n" } } }
    fun tried(): Double { tried { while (true) { if (n++ > 3) return 2.0 } } }
    fun caught(): String { caught { while (true) { if (n++ > 3) return "a$n" } } }
    fun looped(): String { looped { while (true) { if (n++ > 3) return "a$n" } } }
    fun nested(): Int { lock(this) { tried { looped { while (true) { if (n++ > 3) return n } } } } }
    fun free(): String { free { if (n++ > 3) return "a$n" }; return "e" }
    fun inLambda(): String { val g: () -> String = { lock(this) { while (true) { tick() } }; "" }; return g() }
    suspend fun lockedSuspends(): Long { waits(); lock(this) { while (true) { if (n++ > 3) return 6L } } }
    // Inline functions with such ends
    fun ofLibrary(): String = "x" + endless { tick() }
    fun own(): String = "x" + ownEnd { tick() }
    fun ownLong(): Long = 1 + ownLong(this) { tick() }
    fun ownSkipped(): Double = 1 + ownSkipped { tick() }
    suspend fun ownSuspends(): String = "x" + ownSuspends { tick() }
}

fun show(name: String, f: () -> Any?) = println(name + ": " + try { f() } catch (e: IllegalStateException) { e.message })

fun main() {
    show("text") { Ends().text() }; show("long") { Ends().long() }; show("double") { Ends().double() }; show("nullable") { Ends().nullable() }
    show("nothing") { Ends().nothing() }; show("unit") { Ends().unit() }; show("value") { Ends().value() }; show("unsigned") { Ends().unsigned() }
    show("generic") { Ends().generic("") }; show("omitted") { Ends().omitted() }; show("getter") { Ends().getter }; show("local") { Ends().local() }
    show("localLong") { Ends().localLong() }; show("localNothing") { Ends().localNothing() }; show("tail") { Ends().tail(3) }
    show("suspends") { run { Ends().suspends() } }; show("suspendsLong") { run { Ends().suspendsLong() } }
    show("branch") { Ends().branch() }; show("branches") { Ends().branches() }; show("thrown") { Ends().thrown() }
    show("skippedText") { Ends().skippedText() }; show("skippedLong") { Ends().skippedLong() }; show("skippedChar") { Ends().skippedChar().code }
    show("skippedLocal") { Ends().skippedLocal() }; show("skippedSuspends") { run { Ends().skippedSuspends() } }
    show("skippedAtOnce") { run { Ends().skippedAtOnce() } }; show("skippedLocalSuspends") { run { Ends().skippedLocalSuspends() } }
    show("locked") { Ends().locked() }; show("lockedLong") { Ends().lockedLong() }; show("lockedUnit") { Ends().lockedUnit() }; show("lockedEnd") { Ends().lockedEnd() }
    show("lockedValue") { Ends().lockedValue() }; show("lockedReturn") { Ends().lockedReturn() }; show("lockedReturns") { Ends().lockedReturns() }
    show("lockedThrows") { Ends().lockedThrows() }; show("plain") { Ends().plain() }; show("tried") { Ends().tried() }; show("caught") { Ends().caught() }
    show("looped") { Ends().looped() }; show("nested") { Ends().nested() }; show("free") { Ends().free() }; show("inLambda") { Ends().inLambda() }
    show("lockedSuspends") { run { Ends().lockedSuspends() } }; show("ofLibrary") { Ends().ofLibrary() }; show("own") { Ends().own() }
    show("ownLong") { Ends().ownLong() }; show("ownSkipped") { Ends().ownSkipped() }; show("ownSuspends") { run { Ends().ownSuspends() } }
}
