// What a check of `box?.value` says is known of `box.value`, and the other way round: a safe read is of the same value.
interface P { fun p(): String }
interface Q { fun q(): String }
class Both(val name: String) : P, Q { override fun p() = "$name.p"; override fun q() = "$name.q" }
class OnlyQ : Q { override fun q() = "only q" }
enum class E { X, Y, Z }
@JvmInline value class Id(val number: Int)
sealed interface S
class A(val a: String) : S
class B(val b: String) : S
class Box(val v: Any?, val p: P? = null, val e: E? = null, val flag: Boolean? = null, val s: S? = null, val run: (() -> String)? = null) { val inner: Box? = null }
class Whole(val p: P, val e: E, val n: Int)
class Generic<T>(val v: T)
fun <T> next(value: T): T = value

fun maybe(y: Box?): String { if (y?.v !is Q?) return "no Q"; return if (y?.v != null) y.v.q() else "null" }
fun safely(y: Box?): String { if (y?.v !is Q?) return "no Q"; return y?.v?.q() ?: "null" }
fun stepByStep(y: Box?): String { if (y?.v !is Q?) return "no Q"; if (y == null) return "no box"; if (y.v == null) return "null"; return y.v.q() }
fun two(y: Box?): String { if (y?.v !is Q?) return "no Q"; return if (y?.v is P) y.v.p() + y.v.q() else "no P" }
fun cast(y: Box?): String { y?.v as Q?; return if (y?.v != null) y.v.q() else "null" }
fun castSurely(y: Box?): String { y?.v as Q; return y.v.q() }
fun alias(y: Box?): String { val n = y?.v; if (n !is Q?) return "no Q"; return if (n != null) y.v.q() + n.q() else "null" }
fun aliasSurely(y: Box?): String { val n = y?.v; if (n !is Q) return "no Q"; return y.v.q() }
fun aliasChecked(y: Box?): String { val n = y?.v; if (n == null) return "null"; if (y.v !is Q) return "no Q"; return n.q() }
fun aliasOfNull(y: Box?): String { val n = y?.v; if (y == null) return "no box"; if (y.v !is Q?) return "no Q"; return n?.q() ?: "null" }
fun readAgain(y: Box?): String { if (y?.v !is Q?) return "no Q"; val z = y?.v; return if (z != null) z.q() else "null" }
fun typed(y: Box?): String { if (y?.v !is Q?) return "no Q"; val z: Q? = y?.v; return z?.q() ?: "null" }
fun subject(y: Box?): String = when (y?.v) { is Q? -> y?.v?.q() ?: "null"; else -> "no Q" }
fun subjectInt(y: Box?): Int = when (y?.v) { is Int -> y.v + 1; null -> 0; is String -> y.v.length; else -> -1 }
fun number(y: Box?): Int { if (y?.v !is Int?) return -1; val n = y?.v; return if (n == null) 0 else n + 1 }
fun numberSafely(y: Box?): Int { if (y?.v !is Int?) return -1; return (y?.v ?: 41) + 1 }
fun known(y: Box): String { if (y.v !is Q) return "no Q"; return y?.v.q() }
fun variable(start: Box?): String { var y = next(start); if (y?.v !is Q?) return "no Q"; val s = if (y?.v != null) y.v.q() else "null"; y = null; return s + y }
fun entry(y: Box?): String { if (y?.e == E.X) return "x"; return when (y?.e) { E.Y -> "y"; E.Z -> "z"; null -> "null" } }
fun entryOfBox(y: Box?): String { if (y?.e == E.X || y == null) return "x or no box"; return when (y.e) { E.Y -> "y"; E.Z -> "z"; null -> "null" } }
fun entryKnown(y: Box?): String { if (y?.e == null) return "null"; return when (y?.e) { E.X -> "x"; E.Y -> "y"; E.Z -> "z" } }
fun flag(y: Box?): String { if (y?.flag == true) return "true"; return when (y?.flag) { false -> "false"; null -> "null" } }
fun subclass(y: Box?): String { if (y?.s is A) return y.s.a; return when (y?.s) { is B -> y.s.b; null -> "null" } }
fun whole(y: Whole?): String { if (y?.p !is Q?) return "no Q"; if (y == null) return "null"; return y.p.p() + y.p.q() + y.e + y.n }
fun wholeAlias(y: Whole?): String { val n = y?.p; if (n is Q) return n.p() + n.q() + y.p.q(); return if (n == null) "null" else n.p() }
fun generic(y: Generic<out Any?>?): String { if (y?.v !is String?) return "no String"; return y?.v?.uppercase() ?: "null" }
fun id(y: Box?): Int { if (y?.v !is Id?) return -1; return y?.v?.number ?: 0 }
fun called(y: Box?): String { if (y?.run == null) return "null"; return y.run() + y?.run() }
fun held(y: Box?): String { val b = y?.v is P; if (y?.v !is Q?) return "no Q"; return if (b) y.v.p() + y.v.q() else "no P" }
fun heldNull(y: Box?): String { val b = y?.v == null || y.p == null; if (y?.v !is Q?) return "no Q"; return if (b) "null" else y.v.q() + y.p.p() }
fun asserted(y: Box?): String { if (y?.v !is Q?) return "no Q"; y?.v!!; return y.v.q() }
fun required(y: Box?): String { if (y?.v !is Q?) return "no Q"; return requireNotNull(y?.v).q() + y.v.q() }
fun elvis(y: Box?): String { if (y?.v !is Q?) return "no Q"; val q = y?.v ?: return "null"; return q.q() + y.v.q() }
class Holder(val box: Box?) { fun f(): String { if (box?.v !is Q?) return "no Q"; return if (box?.v != null) box.v.q() else "null" } }

fun main() {
    for (y in listOf(null, Box(null), Box(Both("both")), Box(OnlyQ()), Box("text"), Box(1), Box(Id(7)))) {
        println(listOf(maybe(y), safely(y), stepByStep(y), two(y), alias(y), aliasSurely(y), aliasChecked(y), aliasOfNull(y), readAgain(y), typed(y), subject(y), variable(y), held(y), heldNull(y), elvis(y), Holder(y).f()))
        println(listOf(subjectInt(y), number(y), numberSafely(y), id(y)))
        for (f in listOf(::cast, ::castSurely, ::asserted, ::required)) println(try { f(y) } catch (e: RuntimeException) { e::class.simpleName })
    }
    println(listOf(known(Box(OnlyQ())), heldNull(Box(OnlyQ(), Both("p")))))
    for (y in listOf(null, Box(1), Box(1, e = E.X), Box(1, e = E.Y), Box(1, e = E.Z))) println(listOf(entry(y), entryOfBox(y), entryKnown(y)))
    println(listOf(flag(null), flag(Box(1)), flag(Box(1, flag = true)), flag(Box(1, flag = false))))
    println(listOf(subclass(null), subclass(Box(1)), subclass(Box(1, s = A("a"))), subclass(Box(1, s = B("b")))))
    for (y in listOf(null, Whole(Both("whole"), E.X, 1), Whole(object : P { override fun p() = "p" }, E.Y, 2))) println(listOf(whole(y), wholeAlias(y)))
    println(listOf(generic(null), generic(Generic(null)), generic(Generic("text")), generic(Generic(1)), called(null), called(Box(1)), called(Box(1, run = { "run " }))))
}
