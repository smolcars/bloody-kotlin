// LIBRARY: friend
// An internal inline function that calls a private one, a protected constructor or a value class's private one,
// and an object copied from it: copies in other files, packages and modules call what they can't see through accessors.
import l.*
import o.step
fun main() {
    o.other()
    step("test interface's own") { Face.own { "?" } }
    step("test interface's private inline") { Face.use(object : Face {}) { "!" } }
    step("test inner object") { A("a").B("b").C().obj { "!" } }
    step("test local delegate") { K().obj { "!" } }
    step("test secondary") { Two.direct { "ab" } }
    step("test omitted") { Two.omitted { "abc" } }
    step("test value class") { V.of(1).next { 2 } }
    step("test value class in object") { V.of(1).obj { 3 } }
    step("test two levels") { Deep().all { 4 } }
    step("test object of two levels") { Deep().allObj { 5 } }
    step("test interface's private members") { Counter.direct { 1 } }
}
// FILE: lib/Lib.kt
package l
import kotlin.reflect.KProperty
class Named { operator fun getValue(t: Any?, p: KProperty<*>) = p.name }
interface Face {
    private inline fun hid(b: () -> String): String { val x by Named(); return x + b() }
    companion object {
        internal inline fun use(f: Face, b: () -> String) = f.hid(b)
        internal inline fun own(b: () -> String): String { val z by Named(); return z + b() }
    }
}
class A(private val a: String) { inner class B(private val b: String) { inner class C {
    internal inline fun obj(crossinline f: () -> String): Any = object { override fun toString() = a + b + f() }
} } }
class K { internal inline fun obj(crossinline b: () -> String): Any { val y by Named(); return object { override fun toString() = y + b() } } }
open class Two(val a: Int) {
    protected constructor(s: String) : this(s.length)
    protected constructor(s: String, n: Int, m: Int = 5) : this(s.length + n + m)
    companion object {
        internal inline fun direct(b: () -> String) = Two(b()).a
        internal inline fun omitted(b: () -> String) = Two(b(), 2).a
    }
}
@JvmInline value class V private constructor(val n: Int) {
    internal inline fun next(b: () -> Int) = V(n + b())
    internal inline fun obj(crossinline b: () -> Int): Any = object { override fun toString() = V(n + b()).toString() }
    companion object { fun of(n: Int) = V(n) }
}
class Deep {
    private var hidden = 1
    private fun secret(x: Int = 2) = hidden + x
    private inline fun one(b: () -> Int): Int { hidden += b(); return secret() }
    private inline fun two(b: () -> Int) = one { b() + secret(1) }
    internal inline fun all(b: () -> Int) = two(b)
    private inline fun make(crossinline b: () -> Int): Any = object { override fun toString() = (hidden + b()).toString() }
    internal inline fun allObj(crossinline b: () -> Int) = make { b() + 1 }
}
interface Counter {
    companion object {
        private var count = 1
        private fun up(n: Int = 2) = count + n
        internal inline fun direct(b: () -> Int): Int { count += b(); return up() }
    }
}
// FILE: lib/Other.kt
package o
import l.*
fun step(name: String, f: () -> Any?) = println(name + " " + f())
fun other() {
    step("interface's own") { Face.own { "?" } }
    step("interface's private inline") { Face.use(object : Face {}) { "!" } }
    step("inner object") { A("a").B("b").C().obj { "!" } }
    step("local delegate") { K().obj { "!" } }
    step("secondary") { Two.direct { "ab" } }
    step("omitted") { Two.omitted { "abc" } }
    step("value class") { V.of(1).next { 2 } }
    step("value class in object") { V.of(1).obj { 3 } }
    step("two levels") { Deep().all { 4 } }
    step("object of two levels") { Deep().allObj { 5 } }
    step("interface's private members") { Counter.direct { 1 } }
}
