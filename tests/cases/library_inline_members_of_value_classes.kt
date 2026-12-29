// CASE: suspend members of a library's value class
// FILE: lib/Lib.kt
package lib

import kotlin.coroutines.*

suspend fun hop(x: Int): Int = suspendCoroutine { c ->
    waiting = { c.resume(x) }
}

var waiting: (() -> Unit)? = null

fun drive(f: suspend () -> Any?): String {
    var result = "unfinished"
    f.startCoroutine(Continuation(EmptyCoroutineContext) { result = it.fold({ "$it" }, { "$it" }) })
    var steps = 0
    while (true) {
        val next = waiting ?: break
        waiting = null
        steps++
        next()
    }
    return "$result in $steps"
}

interface Walk { suspend fun walk(k: Int): Int }

@JvmInline
value class V(val n: Int) : Walk {
    suspend inline fun after(a: (Int) -> Int): Int {
        val x = hop(n)
        return a(x) + n
    }
    suspend inline fun passes(a: suspend (Int) -> Int): Int {
        val x = a(n)
        return x + hop(1)
    }
    suspend inline fun usual(k: Int = n * 2, a: (Int) -> Int = { it + 1 }): Int {
        val x = hop(k)
        return a(x) + n
    }
    suspend inline fun local(a: () -> Int): Int {
        val twice: suspend (Int) -> Int = { hop(it) * 2 }
        val x = twice(n)
        return x + a()
    }
    suspend inline fun kept(crossinline a: suspend (Int) -> Int): Int {
        val f: suspend () -> Int = { a(n) + hop(n) }
        return f()
    }
    suspend inline fun next(a: (V) -> V): V {
        val x = hop(n)
        return a(V(x + 1))
    }
    suspend inline fun V.plus2(a: () -> Int): V {
        val x = hop(n)
        return V(x + this@V.n + a())
    }
    suspend inline fun outer(a: (Int) -> Int): Int {
        val x = after { a(it) }
        return x + 100
    }
    @PublishedApi internal suspend inline fun shown(a: () -> Int): Int = hop(n) + a()
    suspend inline fun shows(a: () -> Int): Int = shown(a)
    override suspend inline fun walk(k: Int): Int = hop(k) + n
}

@JvmInline
value class L<T : Any>(val list: List<T>) {
    suspend inline fun <R> each(a: (T) -> R): List<R> {
        val all = mutableListOf<R>()
        for (x in list) {
            hop(1)
            all += a(x)
        }
        return all
    }
    suspend inline fun firstOr(a: () -> T): T = list.firstOrNull() ?: a()
}

@JvmInline
value class S(val s: String?) {
    suspend inline fun both(a: (S) -> S): S {
        val x = a(this)
        hop(0)
        return a(x)
    }
}

// FILE: Main.kt
import lib.*

suspend fun early(v: V): String {
    val x = v.after { if (it == 3) return "early"; hop(it) }
    return "late $x"
}

fun main() {
    val v = V(5)
    println(drive { v.after { it * 2 } })
    println(drive { v.after { hop(it) + hop(1) } })
    println(drive { v.passes { hop(it) * 3 } })
    println(drive { v.usual() })
    println(drive { v.usual(1) { hop(it) - 1 } })
    println(drive { v.local { hop(7) } })
    println(drive { v.kept { hop(it) + 1 } })
    println(drive { v.next { V(hop(it.n) * 2) } })
    println(drive { with(v) { V(1).plus2 { hop(10) } } })
    println(drive { v.outer { hop(it) } })
    println(drive { v.shows { hop(3) } })
    println(drive { v.walk(4) })
    println(drive { early(V(3)) + early(V(4)) })
    println(drive { L(listOf("a", "bc")).each { hop(it.length) } })
    println(drive { L(listOf<String>()).firstOr { "none${hop(2)}" } })
    println(drive { S("a").both { S(it.s + hop(1)) } })
    println(drive { S(null).both { hop(1); it } })
}

// CASE: a library's value classes whose suspend members return them
// FILE: lib/Lib.kt
package lib

interface Next<T> { suspend fun next(): T }

@JvmInline
value class Name(val s: String) : Next<Name> {
    suspend fun twice(): Name = Name(s + s)
    override suspend fun next(): Name = Name(s + "+")
}

@JvmInline
value class Count(val n: Int) : Next<Count> {
    suspend fun name(): Label = Label("n$n")
    override suspend fun next(): Count = Count(n + 1)
}

@JvmInline
value class Label(val s: String) {
    suspend fun number(): Count = Count(s.length)
}

// Each overrides a member that returns the other.
@JvmInline
value class There(val s: String) : Next<Back> { override suspend fun next(): Back = Back(s + "b") }

@JvmInline
value class Back(val s: String) : Next<There> { override suspend fun next(): There = There(s + "t") }

// FILE: Main.kt
import kotlin.coroutines.*
import lib.*

suspend fun <T> after(n: Next<T>): T = n.next()

suspend fun all() {
    println(Name("a").twice().next())
    println(after(Name("b")))
    println(Count(12).name().number().next())
    println(after(Count(4)))
    println(There("x").next().next())
    println(after(after(Back("y"))))
}

fun main() {
    ::all.startCoroutine(Continuation(EmptyCoroutineContext) { println(it) })
}

// CASE: inline members that pass their lambda on or keep it
// FILE: lib/Lib.kt
package lib

inline fun twice(f: (Int) -> Int): Int = f(1) + f(2)
inline fun thrice(f: (Int) -> Int): Int = twice(f) + f(3)

@JvmInline
value class V(val n: Int) {
    inline fun pass(f: (Int) -> Int): Int = thrice(f) + n
    inline fun once(f: (Int) -> Int): Int = twice(f) + n
    inline fun obj(crossinline f: (Int) -> Int): Any = object { override fun toString() = "o${f(n)}$n" }
    inline fun obj2(noinline f: (Int) -> Int): Any = object { override fun toString() = "o${f(n)}$n" }
    inline fun obj3(crossinline f: V.(Int) -> Int): Any = object { override fun toString() = "o${this@V.f(n)}$n" }
    inline fun lam(crossinline f: (Int) -> Int): () -> Int = { f(n) + n }
    inline fun nest(crossinline f: (Int) -> Int): () -> () -> Int = { { f(n) + n } }
}

@JvmInline
value class S(val s: String) {
    inline fun obj(crossinline f: (S) -> String): Any = object { override fun toString() = "o${f(this@S)}$s" }
    inline fun lam(crossinline f: (S) -> String): () -> String = { f(this) + s }
}

// FILE: Main.kt
import lib.*

fun a(v: V): String { v.pass { if (it > v.n) return "early $it"; it }; return "late" }
fun b(v: V): String { v.once { if (it > v.n) return "early $it"; it }; return "late" }

fun main() {
    println(a(V(1)) + a(V(4)))
    println(b(V(1)) + b(V(4)))
    println(V(3).obj { it * 2 })
    println(V(3).obj2 { it * 2 })
    println(V(3).obj3 { it * n })
    println(V(3).lam { it * 2 }())
    println(V(3).nest { it * 2 }()())
    println(S("a").obj { it.s + "b" })
    println(S("a").lam { it.s + "b" }())
}
