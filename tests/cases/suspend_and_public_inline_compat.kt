// CASE: suspend inline ending in contract loop that catches exception
// FILE: Main.kt
import kotlin.contracts.*
import kotlin.coroutines.*

@OptIn(ExperimentalContracts::class)
inline fun caught(block: () -> Unit) {
    contract { callsInPlace(block, InvocationKind.EXACTLY_ONCE) }
    try { block() } catch (_: RuntimeException) {}
}

suspend fun tick(): Int = suspendCoroutine { it.resume(1) }

suspend inline fun fStr(): String {
    caught {
        while (true) {
            if (tick() == 1) throw RuntimeException("stop")
        }
    }
}

suspend inline fun fStrBranch(b: Boolean): String {
    if (b) return "ok"
    caught {
        while (true) {
            if (tick() == 1) throw RuntimeException("stop")
        }
    }
}

suspend inline fun fInt(): Int {
    caught {
        while (true) {
            if (tick() == 1) throw RuntimeException("stop")
        }
    }
}

suspend inline fun fIntBranch(b: Boolean): Int {
    if (b) return 42
    caught {
        while (true) {
            if (tick() == 1) throw RuntimeException("stop")
        }
    }
}

fun run(name: String, block: suspend () -> Unit) {
    block.startCoroutine(object : Continuation<Unit> {
        override val context: CoroutineContext get() = EmptyCoroutineContext
        override fun resumeWith(result: Result<Unit>) {
            result.onFailure { println("$name threw ${it.javaClass.simpleName}") }
        }
    })
}

fun main() {
    run("println fStr") { println(fStr()) }
    run("any fStr") { val a: Any? = fStr(); println("any:$a") }
    run("str fStr") { val s: String = fStr(); println(s) }
    run("len fStr") { println(fStr().length) }
    run("branch true") { println("bt:${fStrBranch(true)}") }
    run("branch false") { println(fStrBranch(false)) }
    run("branch false str") { val s: String = fStrBranch(false); println(s) }
    run("any fInt") { val a: Any? = fInt(); println("anyInt:$a") }
    run("println fInt") { println(fInt()) }
    run("int fInt") { val n: Int = fInt(); println(n) }
    run("intBranch true") { val a: Any? = fIntBranch(true); println("ibt:$a") }
    run("intBranch false") { val a: Any? = fIntBranch(false); println("ibf:$a") }
    run("intBranch false int") { val n: Int = fIntBranch(false); println(n) }
}

// CASE: public suspend inline forwarding crossinline suspend lambda into another suspend lambda
// FILE: lib/Lib.kt
package lib

import kotlin.coroutines.*

val waiting = ArrayDeque<() -> Unit>()
suspend fun <T> later(v: T): T = suspendCoroutine { c -> waiting.addLast { c.resume(v) } }

suspend inline fun f(crossinline a: suspend () -> Int): Any? {
    val g: suspend () -> Any? = { "g${a()}" }
    return g()
}

suspend inline fun h(crossinline a: suspend () -> Int) = f(a)
suspend inline fun h2(crossinline a: suspend () -> Int) = h(a)
suspend inline fun hDef(tag: String = "d", crossinline a: suspend () -> Int): Any? = "$tag:${f(a)}"

class Chain(val k: Int) {
    suspend inline fun m(crossinline b: suspend () -> Int): Any? {
        val g: suspend () -> Any? = { "$k:${b()}" }
        return g()
    }
    suspend inline fun callM(crossinline a: suspend () -> Int): Any? = m(a)
}

inline fun leafPlain(a: () -> Int): Int = a() + 1
inline fun midPlain(a: () -> Int): Int = leafPlain(a)
inline fun twicePlain(a: () -> Int): String {
    val first = midPlain(a)
    val second = midPlain { 5 }
    return "$first:$second"
}

inline fun leafCross(crossinline a: () -> Int): Int {
    val g = { a() + 1 }
    return g()
}
inline fun midCross(crossinline a: () -> Int): Int = leafCross(a)
inline fun twiceCross(crossinline a: () -> Int): String {
    val first = midCross(a)
    val second = midCross { 5 }
    return "$first:$second"
}

suspend inline fun leafSusp(crossinline a: suspend () -> Int): Int = a() + 1
suspend inline fun midSusp(crossinline a: suspend () -> Int): Int = leafSusp(a)
suspend inline fun twiceSusp(crossinline a: suspend () -> Int): String {
    val first = midSusp(a)
    val second = midSusp { 42 }
    return "$first:$second"
}

suspend inline fun twiceSuspStored(crossinline a: suspend () -> Int): String {
    val first = h(a)
    val second = h { 5 }
    return "$first:$second"
}

// FILE: Main.kt
import kotlin.coroutines.*
import lib.*

fun go(name: String, fn: suspend () -> Any?) {
    fn.startCoroutine(Continuation(EmptyCoroutineContext) { println("$name: ${it.getOrElse { e -> e.toString() }}") })
    while (waiting.isNotEmpty()) waiting.removeFirst()()
}

suspend fun callH(x: Int) = h { later(x) }
suspend fun callH2(x: Int) = h2 { later(x) }
suspend fun callHDef(x: Int) = hDef { later(x) }
suspend fun callChain(x: Int) = Chain(3).callM { later(x) }

fun main() {
    val p: suspend () -> Int = { later(9) }
    val pv: () -> Int = { 7 }
    go("h") { callH(1) }
    go("h2") { callH2(2) }
    go("hDef") { callHDef(3) }
    go("hVal") { h(p) }
    go("chain") { callChain(4) }
    println("twicePlain: ${twicePlain { 1 }}:${twicePlain(pv)}")
    println("twiceCross: ${twiceCross { 1 }}:${twiceCross(pv)}")
    go("twiceSusp") { twiceSusp { later(4) } }
    go("twiceSuspVal") { twiceSusp(p) }
    go("twiceSuspStored") { twiceSuspStored { later(1) } }
}

// CASE: inline suspend member keeping crossinline suspend lambda in one of its own
// FILE: lib/Lib.kt
package lib

import kotlin.coroutines.*

val waiting = ArrayDeque<() -> Unit>()
suspend fun <T> later(v: T): T = suspendCoroutine { c -> waiting.addLast { c.resume(v) } }

class Box(val tag: String) {
    suspend inline fun m(crossinline a: suspend () -> Int): Any? {
        val g: suspend () -> Any? = { "$tag:${a()}" }
        return g()
    }
    suspend inline fun ret(crossinline a: suspend (Int) -> Int): suspend (Int) -> String = { n -> "$tag:${a(n)}" }
}

@JvmInline
value class VBox(val n: Int) {
    suspend inline fun m(crossinline a: suspend (Int) -> Int): Any? {
        val g: suspend () -> Any? = { "$n:${a(n)}" }
        return g()
    }
}

suspend inline fun withObj(x: Int, crossinline b: suspend () -> Int): Any? {
    val o = object {
        suspend inline fun m(): Any? {
            val g: suspend () -> Any? = { "$x:${b()}" }
            return g()
        }
    }
    return o.m()
}

// FILE: Main.kt
import kotlin.coroutines.*
import lib.*

fun go(name: String, fn: suspend () -> Any?) {
    fn.startCoroutine(Continuation(EmptyCoroutineContext) { println("$name: ${it.getOrElse { e -> e.toString() }}") })
    while (waiting.isNotEmpty()) waiting.removeFirst()()
}

class LocalBox(val tag: String) {
    suspend inline fun m(crossinline a: suspend () -> Int): Any? {
        val g: suspend () -> Any? = { "$tag:${a()}" }
        return g()
    }
    suspend inline fun ret(crossinline a: suspend (Int) -> Int): suspend (Int) -> String = { n -> "$tag:${a(n)}" }
}

fun main() {
    go("lib m") { Box("L").m { later(1) } }
    go("lib ret") { Box("L").ret { later(it + 1) }(2) }
    go("lib vbox") { VBox(3).m { later(it * 2) } }
    go("lib obj") { withObj(4) { later(5) } }
    go("local m") { LocalBox("S").m { later(6) } }
    go("local ret") { LocalBox("S").ret { later(it + 1) }(7) }
}

// CASE: public inline lambda starting with try reading only captured variable
// FILE: lib/Lib.kt
package lib

inline fun <reified T> tryCap(s: String): () -> String? = {
    try {
        s.trim()
    } catch (_: Exception) {
        T::class.simpleName
    }
}

inline fun <reified T> tryFail(s: String?): () -> String? = {
    try {
        s!!.trim()
    } catch (_: Exception) {
        T::class.simpleName
    }
}

class Owner(val prefix: String) {
    inline fun <reified T> tryThis(): () -> String? = {
        try {
            prefix.trim()
        } catch (_: Exception) {
            T::class.simpleName
        }
    }
}

// FILE: Main.kt
import lib.*

fun main() {
    println(tryCap<Int>("  hi  ")())
    println(tryFail<String>(null)())
    println(Owner("  yo  ").tryThis<Long>()())
}

// CASE: public inline bound callable reference as omitted default value
// FILE: lib/Lib.kt
package lib

class Bo(val k: Int) {
    fun h(n: Number): Number = n.toInt() + k
    val p: Int get() = k * 2
    var q: Int = k
}

@JvmInline
value class ValBo(val k: Int) {
    fun h(n: Int): Int = n + k
}

inline fun fClass(g: (Number) -> Number = Bo(1)::h): Number = g(10)
inline fun fPrim(g: (Int) -> Int = 5::plus): Int = g(10)
inline fun fProp(g: () -> Int = Bo(3)::p): Int = g()
inline fun fMutProp(g: () -> Int = Bo(4)::q): Int = g()
inline fun fVal(g: (Int) -> Int = ValBo(5)::h): Int = g(10)
inline fun fNullRecv(b: Bo? = null, g: () -> String = b::toString): String = g()

// FILE: Main.kt
import lib.*

fun main() {
    println(fClass())
    println(fClass { it.toInt() + 2 })
    println(fPrim())
    println(fProp())
    println(fMutProp())
    println(fVal())
    println(fNullRecv())
    println(fNullRecv(Bo(7)) { "custom" })
}
