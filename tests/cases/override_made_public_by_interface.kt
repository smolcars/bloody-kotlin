// Parent's members override a protected and a public one, and D's a public one of a protected: they are public.
interface I { fun Int.ext(): Int; val Int.p: Int; val q: Int; var r: Int }
open class Grand { protected open fun Int.ext(): Int = 1; protected open val Int.p: Int get() = 1; protected open val q = 1; protected open var r = 1 }
open class Parent : Grand(), I { override fun Int.ext(): Int = this + 10; override val Int.p: Int get() = 2; override val q = 3; override var r = 4 }
class Sub : Parent(), I
open class B : Grand() { public override val q = 5 }
class D(override val q: Int) : B()
class E : l.Lib() { override val q = 6; override var Int.v: Int get() = 1; set(x) {}; fun f() = q }

fun main() {
    val i: I = Sub()
    with(i) { r = 7; println(1.ext() + 1.p); println(q + r) }
    println(D(8).q); println(E().f())
    for (c in listOf(Parent::class, D::class, E::class)) {
        println(c.java.declaredMethods.filter { it.name.startsWith("get") || it.name.startsWith("set") }.map { it.name + java.lang.reflect.Modifier.toString(it.modifiers) }.sorted())
    }
}
// FILE: lib/L.kt
package l
open class Lib { protected open val q = 1; protected open var Int.v: Int get() = 2; set(x) {} }
