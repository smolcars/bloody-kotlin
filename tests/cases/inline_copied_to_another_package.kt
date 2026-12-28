// LIBRARY: friend
import l.*
import o.*

// Copies of internal inline functions in another package, of the same module and of its tests, reach
// what the class or file they are from doesn't show other packages.
fun main() {
    other()
    step("test default") { R().use { 1 } }
    step("test super") { C().up { "!" } }
    step("test super of an object") { C().obj { "s" }.name() }
    step("test super property") { C().upProp { "w" } }
    step("test inner") { A("a").B("b").C().use { "!" } }
    step("test inner default") { A("a").B("b").C().call { "!" } }
    step("test inner of three") { A("a").B("b").C().D().use { "!" } }
    step("test inner object") { A("a").B("b").C().obj { "!" } }
    step("test local delegate") { local { "!" } }
    step("test member's delegate") { K().local { "!" } }
    step("test lazy") { lazily { "!" } }
    step("test lateinit") { late { "!" } }
    step("test delegate in an object") { K().obj { "!" } }
    step("test protected constructor") { Base.create { 1 }.copy { 1 }.a }
    step("test protected constructor's default") { Base.default { 1 }.b }
    step("test interface's companion") { Face.use { "!" } }
    step("test interface's companion's member") { Face.count { 1 } }
    step("test value class") { W(1).let { "${it.count { 1 }} ${it.default { 1 }} ${it.next}" } }
}
// FILE: lib/Lib.kt
package l
import kotlin.reflect.KProperty

class R private constructor(val x: Int, val y: Int = 2) {
    constructor() : this(0, 0)
    private var v = 1
    private fun f(n: Int, m: Int = 1) = n + m
    internal inline fun use(b: () -> Int) = f(b())
    internal inline fun make(b: () -> Int) = R(b())
    internal inline fun held(b: () -> Int): Int { v += b(); return v }
}
private fun top(n: Int, m: Int = 1) = n + m
private var tv = 3
internal inline fun topUse(b: () -> Int) = top(b())
internal inline fun topVar(b: () -> Int): Int { tv += b(); return tv }
@JvmInline value class V private constructor(val n: Int) {
    private constructor(a: Int, b: Int = 9, c: Int = 1) : this(a + b + c)
    companion object { internal inline fun make(b: () -> Int) = V(b(), c = 2) }
}

open class P { open fun name() = "p"; open var v = "v" }
class C : P() {
    override fun name() = "c"
    override var v = "cv"
    internal inline fun up(b: () -> String) = super.name() + b()
    internal inline fun upProp(b: () -> String): String { super.v = b(); return super.v + v }
    internal inline fun obj(b: () -> String): P { val s = b(); return object : P() { override fun name() = super.name() + s; } }
    internal inline fun lambda(crossinline b: () -> String): () -> String = { super.name() + b() }
    fun own() = up { "own" }
}

class A(private val a: String) {
    private fun pf(n: Int = 2) = "pf$n"
    inner class B(private val b: String) {
        inner class C {
            internal inline fun use(f: () -> String) = a + b + f()
            internal inline fun call(f: () -> String) = pf() + f()
            internal inline fun obj(f: () -> String): Any { val s = f(); return object { override fun toString() = a + b + s } }
            inner class D { internal inline fun use(f: () -> String) = a + b + f() + this@A.a }
        }
    }
}

class Named { operator fun getValue(t: Any?, p: KProperty<*>) = p.name }
internal inline fun local(b: () -> String): String { val x by Named(); return x + b() }
class K {
    internal inline fun local(b: () -> String): String { val y by Named(); val f = { y }; return f() + b() }
    internal inline fun obj(b: () -> String): Any { val s = b(); return object { val z by Named(); override fun toString() = z + s } }
}
internal inline fun lazily(b: () -> String): String { val x by lazy { "z" }; return x + b() }
private lateinit var name: String
internal inline fun late(b: () -> String): String { name = b(); return name }

open class Base protected constructor(val a: Int, val b: Int = 1) {
    internal inline fun copy(block: () -> Int) = Base(a + block(), 2)
    companion object {
        internal inline fun create(block: () -> Int) = Base(block(), 3)
        internal inline fun default(block: () -> Int) = Base(block())
    }
}
open class Hidden private constructor(val a: Int, val b: Int = 1) {
    companion object { internal inline fun sub(crossinline block: () -> Int): Hidden = object : Hidden(block()) {} }
}
interface Face {
    companion object {
        private var v = 1
        private fun p(a: Int = 1) = a
        fun open() = "open"
        internal inline fun use(block: () -> String) = Face.Companion.open() + block()
        internal inline fun count(block: () -> Int): Int { v += block(); return v + p() }
    }
}
@JvmInline value class W(private val n: Int) {
    private fun deflt(a: Int = 1) = n + a
    internal inline fun default(block: () -> Int) = deflt() + block()
    internal inline fun count(block: () -> Int): Int { count += block(); return count }
    internal inline val next: W get() = W(n + 1)
    companion object { private var count = 7 }
}
// FILE: lib/Other.kt
package o
import l.*

fun step(name: String, f: () -> Any?) = println("$name ${f()}")
class Below : P() { override fun name() = "d"; fun go() = C().up { super.name() + name() } }
fun other() {
    step("default") { R().use { 1 } }
    step("default constructor") { R().make { 1 }.y }
    step("field") { R().held { 1 } }
    step("top default") { topUse { 1 } }
    step("top var") { topVar { 1 } }
    step("value default") { V.make { 1 } }
    step("super") { C().up { "!" } }
    step("super in its class") { C().own() }
    step("super in another subclass") { Below().go() }
    step("super in an object's class") { object : P() { override fun name() = "o"; fun z() = C().up { super.name() + name() } }.z() }
    step("super of an object") { C().obj { "s" }.name() }
    step("super in a lambda") { C().lambda { "r" }() }
    step("super property") { C().upProp { "w" } }
    step("inner") { A("a").B("b").C().use { "!" } }
    step("inner default") { A("a").B("b").C().call { "!" } }
    step("inner of three") { A("a").B("b").C().D().use { "!" } }
    step("inner object") { A("a").B("b").C().obj { "!" } }
    step("local delegate") { local { "!" } }
    step("member's delegate") { K().local { "!" } }
    step("lazy") { lazily { "!" } }
    step("lateinit") { late { "!" } }
    step("delegate in an object") { K().obj { "!" } }
    step("protected constructor") { Base.create { 1 }.copy { 1 }.a }
    step("protected constructor's default") { Base.default { 1 }.b }
    step("object's private constructor") { Hidden.sub { 1 }.a }
    step("interface's companion") { Face.use { "!" } }
    step("interface's companion's member") { Face.count { 1 } }
    step("value class") { W(1).let { "${it.count { 1 }} ${it.default { 1 }} ${it.next}" } }
}
