// A safe call on a value that is smart cast still has the members that the type of the cast inherits, and the private ones of a class that is
// a part of that type itself. Without those it has the public ones of another part. `b?.v` is smart cast as `b.v` is.
interface Plain
interface I { fun mark() = "mark" }
class Box(val v: A)
open class A : Plain {
    private val p = 1
    private var v = 1
    private fun f() = 2
    protected fun own() = 3
    protected val o = 4
    fun <T : A> plain(a: T): Any? = if (a is B) listOf(a.p, a.f()) else 0
    fun <T : A> assigned(a: T): Any? { if (a is B) a.v = 5; return a.v }
    fun <T : A> parameter(a: T): Any? = if (a is I) listOf(a?.p, a?.f(), a?.mark()) else 0
    fun <T : A> parameterAssigned(a: T): Any? { if (a is I) a?.v = 7; return a.v }
    fun value(a: A): Any? = if (a is I) listOf(a?.p, a?.f(), a?.mark()) else 0
    fun valueAssigned(a: A): Any? { if (a is I) a?.v = 8; return a.v }
    fun nullable(a: A?): Any? = if (a is I) a?.p else 0
    fun wide(a: Plain): Any? = if (a is A) a?.p else 0
    fun <T : A> inheritedOfParameter(a: T): Any? = if (a is B) listOf(a?.own(), a?.o) else 0
    fun inherited(a: A): Any? = if (a is B) listOf(a?.own(), a?.o) else 0
    fun ofThis(): Any? = if (this is B) listOf(this?.own(), this?.o) else 0
    fun A.ofReceiver(): Any? = if (this is B) listOf(this?.own(), this?.o) else 0
    fun withoutCast(): Any? = listOf(this?.p, this?.f(), this?.own())
    fun receiverOf(b: B): Any? = b.ofReceiver()
}
class B : A(), I { fun only() = "only"; val also = "also" }

interface Outer {
    private fun secret() = "s"
    private val hidden get() = "h"
    fun <T> first(t: T): Any where T : Outer, T : Sub = if (t is Lower) t.secret() + t.hidden else 0
    fun <T> firstWithoutCast(t: T): Any where T : Outer, T : Sub = t.secret() + t.hidden
    open class In {
        fun <T> outerFirst(t: T): Any? where T : Outer, T : In = if (t is LowerIn) listOf(t?.hidden, t?.secret()) else 0
        fun <T> outerLast(t: T): Any? where T : In, T : Outer = if (t is LowerIn) listOf(t?.hidden, t?.secret()) else 0
    }
}
interface Sub : Outer
open class Lower
class Both : Lower(), Sub
open class LowerIn : Outer.In()
class LowerOuter : LowerIn(), Outer

interface Mark { val p: Int get() = 2; fun q() = 2 }
open class Hiding {
    private val p = 1
    private fun q() = 1
    fun <T> markLast(t: T): Any where T : Hiding, T : Mark = if (t is Below) listOf(t?.p, t?.q()) else 0
    fun <T> markFirst(t: T): Any where T : Mark, T : Hiding = if (t is Below) listOf(t?.p, t?.q()) else 0
}
open class Below : Hiding()
class Marked : Below(), Mark
interface Other { fun secret() = "o"; val hidden get() = "p" }
interface Around {
    private fun secret() = "s"
    private val hidden get() = "h"
    fun <T> otherLast(t: T): Any where T : Within, T : Around, T : Other = t.secret() + t.hidden
    fun <T> otherFirst(t: T): Any where T : Other, T : Within, T : Around = t.secret() + t.hidden
    fun <T> otherOnly(t: T): Any where T : Within, T : Other = t.secret() + t.hidden
}
interface Within : Around
class All : Within, Other

fun chain(b: Box?): Any? = if (b?.v is B) listOf(b?.v?.only(), b?.v?.also) else 0
fun chainOfCast(b: Box?): Any? = if (b?.v is B) b?.v?.only() else b?.v?.hashCode()?.let { "other" }

fun main() {
    val b = B()
    println(listOf(b.plain(b), b.assigned(b), b.parameter(b), b.parameterAssigned(b), b.value(b), b.valueAssigned(b), b.nullable(b), b.nullable(null), b.wide(b)))
    println(listOf(b.inheritedOfParameter(b), b.inherited(b), b.ofThis(), b.receiverOf(b), b.withoutCast()))
    println(listOf(Both().first(Both()), Both().firstWithoutCast(Both()), LowerIn().outerFirst(LowerOuter()), LowerIn().outerLast(LowerOuter())))
    println(listOf(chain(Box(b)), chain(Box(A())), chain(null), chainOfCast(Box(b)), chainOfCast(Box(A())), chainOfCast(null)))
    println(listOf(Marked().markLast(Marked()), Marked().markFirst(Marked()), All().otherLast(All()), All().otherFirst(All()), All().otherOnly(All())))
}
