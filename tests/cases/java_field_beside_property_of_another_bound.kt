// FILE: J.java
public class J {
    public int x = 1;
    public final Object y = "field";
}
// FILE: Below.java
public class Below extends J {
    public int x = 2;
}
// FILE: p/Kept.java
package p;
public class Kept { protected int x = 1; }
// FILE: p/beside.kt
package p
fun besideIt(t: Kept, p: b.Plain): Any = listOf(if (t is b.Plain) t.x else 0, if (p is Kept) p.x else 0)
// FILE: b/Plain.kt
package b
interface Plain { val x: Int }
// FILE: Main.kt
// A Java field is read and assigned before the property of another bound or smart cast, whatever their types are, if the code sees it on a
// value of that bound, and no subclass has a visible one of its own instead.
interface Plain { val x: Int; var y: String }
interface InContext { context(_: String) val x: Int }
class Both : J(), Plain, InContext {
    override val x: Int get() = 9
    context(_: String) override val x: Int get() = 10
    override var y = "property"
}
fun <T> first(t: T): List<Any> where T : J, T : Plain = listOf(t.x, t.y)
fun <T> second(t: T): List<Any> where T : Plain, T : J = listOf(t.x, t.y)
fun <T> inContext(t: T): Int where T : InContext, T : J = with("") { t.x }
fun <T> assign(t: T) where T : Plain, T : J { t.x = 5; println(listOf(t.x, (t as J).x, (t as Plain).x)) }
fun cast(t: J): Any = if (t is Plain) t.x else 0
fun cast2(t: Plain): Any = if (t is J) t.x else 0

open class Kept9 : p.Kept(), b.Plain { override val x get() = 9 }
class Keeps9 : Keeps(), b.Plain { override val x get() = 9 }
open class Keeps : p.Kept() {
    fun ofOthers(t: p.Kept, u: b.Plain): Any = listOf(if (t is b.Plain) t.x else 0, if (u is p.Kept) u.x else 0)
    fun ofItsOwn(t: Keeps, u: b.Plain): Any = listOf(if (t is b.Plain) t.x else 0, if (u is Keeps) u.x else 0, if (u is Keeps9) u.x else 0)
    fun <T> declared(t: T): Any where T : b.Plain, T : Keeps = t.x
    fun <T> assignDeclared(t: T) where T : b.Plain, T : Keeps { t.x = 6; println(t.x) }
}

open class Own : J() { open var x: Any = "own"; val y = 3 }
class OwnBelow : Own()
class OwnPrivate : J() { private val x = "own" }
class OwnProtected : J() { protected val x = "own" }
class RunPrivate : J(), Runnable { private val x = "own"; override fun run() {} }
fun <T : J> own(t: T): Any = if (t is Own) listOf(t.x, t.y) else 0
fun <T : J> ownBelow(t: T): Any = if (t is OwnBelow) listOf(t.x, t.y) else 0
fun <T : J> unseen(t: T): Any = if (t is OwnPrivate) t.x else if (t is OwnProtected) t.x else 0
fun unseenPlain(t: J): Any = if (t is OwnPrivate) t.x else 0
fun J.unseenThis(): Any = if (this is OwnPrivate) this.x else 0
fun J.unseenImplicitly(): Any = if (this is OwnPrivate) x else 0
fun <T> unseenOfSeveral(t: T): Any where T : Runnable, T : J = if (t is RunPrivate) t.x else 0
fun <T : J> below(t: T): Any = if (t is Below) listOf(t.x, t.y) else 0
fun <T : J> assignOwn(t: T) { if (t is Own) { t.x = 8; println(listOf(t.x, (t as J).x)) } }
fun main() {
    println(listOf(first(Both()), second(Both()), inContext(Both()), cast(Both()), cast2(Both())))
    assign(Both())
    println(listOf(Keeps().ofOthers(Kept9(), Kept9()), Keeps().ofItsOwn(Keeps9(), Keeps9()), p.besideIt(Kept9(), Kept9())))
    println(Keeps().declared(Keeps9()))
    Keeps().assignDeclared(Keeps9())
    println(listOf(own(Own()), ownBelow(OwnBelow()), unseen(OwnPrivate()), unseen(OwnProtected()), below(Below())))
    assignOwn(Own())
    println(listOf(unseenPlain(OwnPrivate()), unseenOfSeveral(RunPrivate()), OwnPrivate().unseenThis(), OwnPrivate().unseenImplicitly()))
}
