// Getters of type Unit of interfaces that a class delegates to
package p
import l.*
fun pr(s: String) = println(s)
interface I { val a: Unit; var b: Unit; val c: Unit get() { pr("c") }; val String.d: Unit }
interface G<T> { val v: T; var w: T }
class A : I, G<Unit> {
    override val a: Unit get() { pr("a") }
    override var b: Unit = Unit
    override val String.d: Unit get() { pr("d$this") }
    override val v: Unit get() { pr("v") }
    override var w: Unit get() { pr("w") } set(value) { pr("set $value") }
}
class ByI(i: I) : I by i
class ByG(g: G<Unit>) : G<Unit> by g
class Both(a: A) : I by a, G<Unit> by a
class Other(i: I) : I by i { override val a: Unit get() { pr("other") } }
class LibA : LibI, LibG<Unit> { override val a: Unit get() { pr("lib a") }; override var b: Unit = Unit; override val v: Unit get() { pr("lib v") } }
class ByLib(i: LibI, g: LibG<Unit>) : LibI by i, LibG<Unit> by g
abstract class Above(i: I) : I by i
class Below(i: I) : Above(i) { override val c: Unit get() { pr("below"); super.c } }
fun <T> read(g: G<T>): T = g.v
fun main() {
    val i = ByI(A())
    println(i.a); println(i.b); i.b = Unit; println(i.c); with(i) { println("x".d) }
    val asI: I = i
    println(asI.a); println(asI.b); println(asI.c)
    val g = ByG(A())
    println(g.v); println(g.w); g.w = Unit; println(read(g)); println((g as G<*>).v)
    println(Both(A()).a); println(Both(A()).v); println(Other(A()).a); println(Other(A()).b)
    println(Below(A()).a); println(Below(A()).c); println((Below(A()) as I).c)
    println(object : I by i {}.a); println((object : G<Unit> by g {}).w)
    println(i::a.get()); println(I::b.get(i)); println(ByG::v.get(g))
    val l = ByLib(LibA(), LibA())
    println(l.a); println(l.b); l.b = Unit; println(l.c); println(l.v); println((l as LibI).a); println((l as LibG<*>).v); println(object : LibI by l {}.c)
    for (c in listOf(I::class, G::class, LibI::class, ByLib::class, ByI::class, ByG::class, Both::class))
        println(c.java.declaredMethods.map { "${it.name} ${it.returnType.name}" }.sorted())
}
// FILE: lib/L.kt
package l
interface LibI { val a: Unit; var b: Unit; val c: Unit get() { println("lib c") } }
interface LibG<T> { val v: T }
