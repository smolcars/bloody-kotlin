// WRONG CLASSES: line 55 isn't in the source map
// LIBRARY: friend
// An object expression in an internal inline function is copied with its class if it runs a crossinline lambda:
// what it needs of the classes around it is there for copies in other files, packages and modules.
import l.*
import o.step
fun main() {
    same(); o.other()
    step("test interface's private inline") { Face.use(object : Face {}) { "!" } }
    step("test interface's omitted") { Has.run(object : Has {}) { 1 } }
    step("test own delegate") { Loc().own { "!" } }
    step("test local delegate") { Loc().local { "!" } }
    step("test nested") { Loc().nest { "!" } }
    step("test class's delegate") { Loc().mine { "!" } }
    step("test inner") { Out().In().run { 1 } }
    step("test private members") { K().run { 1 } }
    step("test forwarded") { Pass.use(object : Pass {}) { 1 } }
    step("test lambda") { Late.use(object : Late {}) { 1 } }
    step("test super") { Super.use(object : Super {}) { "!" } }
}
// FILE: lib/Lib.kt
package l
import kotlin.reflect.KProperty
class Named { operator fun getValue(t: Any?, p: KProperty<*>) = p.name }
interface Face {
    private inline fun hid(b: () -> String): String { val x by Named(); return x + b() }
    companion object { internal inline fun use(f: Face, b: () -> String) = f.hid(b) }
}
interface Has {
    private fun deflt(a: Int, b: Int = 10) = a + b
    companion object { internal inline fun run(has: Has, crossinline block: () -> Int) = object { fun go() = has.deflt(block()) }.go() }
}
// A private inline function's object or lambda gets into the copies of the function that calls it.
interface Pass {
    private fun deflt(a: Int, b: Int = 10) = a + b
    companion object {
        private inline fun wrap(p: Pass, crossinline block: () -> Int) = object { fun go() = p.deflt(block()) }.go()
        internal inline fun use(p: Pass, crossinline block: () -> Int) = wrap(p, block)
    }
}
interface Late {
    private fun deflt(a: Int, b: Int = 10) = a + b
    companion object {
        private inline fun wrap(l: Late, crossinline block: () -> Int) = call { l.deflt(block()) }
        internal inline fun use(l: Late, crossinline block: () -> Int) = wrap(l, block)
    }
}
fun call(f: () -> Int) = f()
interface Based { fun name() = "N" }
interface Super : Based {
    private inline fun hid(f: () -> String) = super<Based>.name() + f()
    companion object { internal inline fun use(s: Super, f: () -> String) = s.hid(f) }
}
class Loc {
    private val del by Named()
    internal inline fun own(crossinline b: () -> String) = object { val z by Named(); override fun toString() = z + b() }.toString()
    internal inline fun local(crossinline b: () -> String) = object { fun go(): String { val x by Named(); val l = { x + b() }; return l() } }.go()
    internal inline fun nest(crossinline b: () -> String) = object { val y by Named(); fun go() = object { val z by Named(); override fun toString() = y + z + b() }.toString() }.go()
    internal inline fun mine(crossinline b: () -> String) = object { fun go() = del + b() }.go()
}
class Out { private val o = 7; inner class In { val i = 1
    internal inline fun run(crossinline b: () -> Int) = object { fun go() = this@Out.hashCode() - this@Out.hashCode() + i + b() }.go() }
}
class K {
    private val p = 5; private var v = 1; private fun f(a: Int) = a + p
    internal inline fun run(crossinline b: () -> Int) = object { fun go(): Int { v += b(); return f(v) } }.go()
    internal inline fun omitted(crossinline b: () -> Int) = object { fun go() = deflt(b()) }.go()
    private fun deflt(a: Int, b: Int = 10) = a + b
}
@JvmInline value class V private constructor(val n: Int = 3) {
    private constructor(a: Int, b: Int, c: Int = 4) : this(a + b + c)
    companion object { internal inline fun make(crossinline b: () -> Int) = object { fun go() = V().n + V(b(), 2).n }.go() }
}
open class Prot protected constructor(val n: Int, val m: Int = 5) {
    protected constructor(s: String) : this(s.length)
    companion object { internal inline fun make(crossinline b: () -> Int) = object { fun go() = Prot(b()).let { it.n + it.m } + Prot("abc").n }.go() }
}
class Priv private constructor(val n: Int = 3) { companion object { internal inline fun make(crossinline b: () -> Int) = object { fun go() = Priv().n + b() + Priv(2).n }.go() } }
private fun top(a: Int, b: Int = 10) = a + b
internal inline fun top(crossinline b: () -> Int) = object { fun go() = top(b()) + top(1, 2) }.go()
// FILE: lib/Same.kt
package l
import o.step
fun same() {
    step("interface's private inline") { Face.use(object : Face {}) { "!" } }
    step("interface's omitted") { Has.run(object : Has {}) { 1 } }
    step("own delegate") { Loc().own { "!" } }
    step("local delegate") { Loc().local { "!" } }
    step("nested") { Loc().nest { "!" } }
    step("class's delegate") { Loc().mine { "!" } }
    step("inner") { Out().In().run { 1 } }
    step("private members") { K().run { 1 } }
    step("forwarded") { Pass.use(object : Pass {}) { 1 } }
    step("lambda") { Late.use(object : Late {}) { 1 } }
    step("super") { Super.use(object : Super {}) { "!" } }
    step("omitted") { K().omitted { 1 } }
    step("value class") { V.make { 1 } }
    step("protected constructors") { Prot.make { 2 } }
    step("private constructor") { Priv.make { 1 } }
    step("top level") { top { 1 } }
}
// FILE: lib/Other.kt
package o
import l.*
fun step(name: String, f: () -> Any?) = println("$name ${f()}")
fun other() {
    step("other interface's private inline") { Face.use(object : Face {}) { "!" } }
    step("other interface's omitted") { Has.run(object : Has {}) { 1 } }
    step("other own delegate") { Loc().own { "!" } }
    step("other local delegate") { Loc().local { "!" } }
    step("other nested") { Loc().nest { "!" } }
    step("other class's delegate") { Loc().mine { "!" } }
    step("other inner") { Out().In().run { 1 } }
    step("other private members") { K().run { 1 } }
    step("other forwarded") { Pass.use(object : Pass {}) { 1 } }
    step("other lambda") { Late.use(object : Late {}) { 1 } }
    step("other super") { Super.use(object : Super {}) { "!" } }
}
