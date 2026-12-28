// LIBRARY: friend
import kotlin.coroutines.*
import l.*

// Tests copy a library's internal inline functions, whose private members they reach by accessors only.
fun step(name: String, block: () -> Any?) = println("$name ${block()}")
fun main() {
    val r = Reader(2)
    step("field") { r.field { it } }
    step("setter") { r.setter { }; r.show() }
    step("two") { r.two { 5L }; r.show() }
    step("call") { r.call { 1 } }
    step("loop") { Loop().each { println(it) } }
    step("many") { r.many { 1 } }
    step("late") { r.lateOne { "l" } }
    step("extension") { r.extension { 1 } }
    step("make") { r.make { 8 }.let { it.name + it.show() } }
    step("lambda") { r.lambda { 1 }() }
    step("property") { r.property }
    step("companion") { r.companion { 1 } }
    step("jvmStatic") { r.jvmStatic { "x" } }
    step("top") { topUse { 3 } }
    step("object") { Single.use { 3 } }
    step("protected") { Guard().use { 3 } }
    val c = Child()
    step("up") { c.up { "!" } }
    step("upProp") { c.upProp { "!" } }
    step("lazy") { c.lazily { "!" } }
    step("defaults") { c.defaults { "!" } }
    step("default constructor") { Few.make { 1 }.let { "$it ${Few.inner { 2 }}" } }
    step("default functions") { "${topDefaults { 1 }} ${Defaults.use { 2 }} ${Defaults.static { 3 }} ${Few.static { 4 }}" }
    step("default value") { Amount.make { 1 } }
    step("default interface") { object : Has {}.let { h -> "${h.use { 1 }} ${Has.default(h) { 1 }}" } }
    step("topLazy") { topLazily { "!" } }
    step("custom") { custom { 4 } }
    step("enum") { E.B.use { 1 } }
    step("face") { Face.use { "!" } + Face.member(object : Face {}) { "!" } }
    step("inner") { Outer("o").Inner("i").use { "!" } }
    step("value") { "${V(1).use { 1 }} ${V(1).default { 1 }} ${V(1).count { 1 }} ${V(1).next}" }
    step("two") { Two.make { "t" }.s }
    step("suspend") { var r: Any? = null; suspend { Lazy2().use { "!" } }.startCoroutine(Continuation(EmptyCoroutineContext) { r = it.getOrThrow() }); r }
}
// FILE: lib/Lib.kt
package l
class Reader private constructor(private var peeked: Int, val name: String) {
    constructor(n: Int) : this(n, "public")
    var limit = 1; private set
    private var long = 1L
    private val fixed = "f"
    private lateinit var late: String
    private var Int.ext: Int
        get() = this + peeked
        set(v) { peeked = v + this }
    private fun secret(n: Int) = n + peeked
    private fun <T> generic(t: T, vararg more: T) = "$t ${more.size}"

    internal inline fun <T> field(block: (Int) -> T): T { val n = peeked; peeked = 0; peeked += 5; peeked++; return block(n + peeked) }
    internal inline fun setter(block: () -> Unit) { limit = 3; block(); limit += 1 }
    internal inline fun two(block: () -> Long) { long += block(); long++ }
    internal inline fun call(block: () -> Int) = secret(block()) + fixed.length
    internal inline fun many(block: () -> Int) = generic(block(), 1, 2)
    internal inline fun lateOne(block: () -> String): String { late = block(); return late }
    internal inline fun extension(block: () -> Int): Int { val n = block(); n.ext = 4; return n.ext }
    internal inline fun make(block: () -> Int) = Reader(block(), "private")
    internal inline fun lambda(crossinline block: () -> Int): () -> Int = { block() + peeked }
    internal inline val property: Int get() = peeked
    fun show() = "$peeked $limit $long"
    companion object {
        private var count = 7
        private fun next() = ++count
        private const val C = 9
        @JvmStatic private fun static() = "s"
    }
    internal inline fun companion(block: () -> Int) = next() + count + C + block()
    internal inline fun jvmStatic(block: () -> String) = static() + block()
}
private var top = 1
private fun topFun() = top + 1
internal inline fun topUse(block: () -> Int): Int { top += block(); return topFun() }
object Single { private var s = 1; internal inline fun use(block: () -> Int): Int { s += block(); return s } }
open class Guarded { protected var guarded = 1; protected fun prot() = 2 }
class Guard : Guarded() { internal inline fun use(block: () -> Int): Int { guarded += block(); return guarded + prot() } }
open class Parent { open fun name() = "parent"; open val p get() = 1 }
class Child : Parent() {
    override fun name() = "child"
    override val p get() = 2
    internal inline fun up(block: () -> String) = super.name() + block()
    internal inline fun upProp(block: () -> String) = "" + super.p + block()
    private val lazyOne by lazy { "lazy" }
    internal inline fun lazily(block: () -> String) = lazyOne + block()
    private fun deflt(a: Int = 1, b: String = "b") = "$a$b"
    internal inline fun defaults(block: () -> String) = deflt() + deflt(2) + block()
}
class Few private constructor(val a: Int, val b: String = "b$a", val c: Long = 3) {
    override fun toString() = "$a $b $c"
    companion object {
        internal inline fun make(block: () -> Int) = Few(block())
        internal inline fun inner(block: () -> Int) = Few(block(), c = 5)
        @JvmStatic private fun shared(a: Int, b: Int = 6) = a + b
        internal inline fun static(block: () -> Int) = shared(block())
    }
}
private fun topDeflt(a: Int, b: Size = Size(4)) = "$a $b"
@JvmInline value class Size(val n: Int)
internal inline fun topDefaults(block: () -> Int) = topDeflt(block())
object Defaults {
    private var held = 7
    private fun deflt(a: Int, b: Int = held) = a + b
    @JvmStatic private fun fixed(a: Int, b: Int = 8) = a + b
    internal inline fun use(block: () -> Int) = deflt(block())
    internal inline fun static(block: () -> Int) = fixed(block())
}
@JvmInline value class Amount private constructor(val n: Int) {
    private constructor(a: Int, b: Int = 9, c: Int = 1) : this(a + b + c)
    companion object { internal inline fun make(block: () -> Int) = Amount(block(), c = 2) }
}
interface Has {
    private fun deflt(a: Int, b: Int = 10) = a + b
    fun f() = deflt(1)
    companion object { internal inline fun default(has: Has, block: () -> Int) = has.deflt(block()) }
}
internal inline fun Has.use(block: () -> Int) = f() + block()
private val topLazy by lazy { "toplazy" }
internal inline fun topLazily(block: () -> String) = topLazy + block()
private var topCustom: Int
    get() = 5
    set(v) { last = v }
private var last = 0
internal inline fun custom(block: () -> Int): Int { topCustom = block(); topCustom += 2; return last }
enum class E(private val code: Int) { A(1), B(2); internal inline fun use(block: () -> Int) = code + block() }
interface Face {
    private fun hidden() = "hidden"
    companion object {
        private val c = "c"
        fun open() = "open"
        internal inline fun use(block: () -> String) = c + block() + Face.Companion.open()
        internal inline fun member(face: Face, block: () -> String) = face.hidden() + block()
    }
}
class Outer(private val o: String) { inner class Inner(private val i: String) { internal inline fun use(block: () -> String) = o + i + block() } }
@JvmInline value class V(private val v: Int) { private fun plus() = v + 1; internal inline fun use(block: () -> Int) = v + plus() + block()
    private fun deflt(a: Int = 1) = v + a
    internal inline fun default(block: () -> Int) = deflt() + block()
    internal inline fun count(block: () -> Int): Int { count += block(); return count }
    internal inline val next: V get() = V(v + 1)
    companion object { private var count = 7 }
}
class Two private constructor(val s: String) { internal companion object { internal inline fun make(block: () -> String) = Two(block()) } }
class Lazy2 { private suspend fun s() = "s"; internal suspend inline fun use(block: () -> String) = s() + block() }
class Loop {
    private var i = 0
    private operator fun iterator() = this
    private operator fun hasNext() = i < 2
    private operator fun next() = i++
    internal inline fun each(b: (Int) -> Unit) { for (x in this) b(x) }
    fun own() { for (x in this) println(x) }
}
