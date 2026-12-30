// CASE: arguments of a constructor through a typealias
// NAMES:
open class Op<X, Y>(val x: X, val y: Y)
typealias OW<T> = Op<T, List<T>>
typealias OI = Op<Int, String>
class Sub : OW<Int>(1, listOf("a"))
class Sub2 : OI("a", 1)
class Sub3(a: String) : OW<Int>(a, listOf(1))
val o = OI("a", 1)
val p = OW<Int>("a", listOf(1))
val q = OW(1, listOf("a"))
val r = object : OI(1, 1) {}
class Pair2<A, B>(val a: A, val b: B)
typealias Pr = Pair2<Int, String>
val s = Pr(1, 1)
val t: Pr = Pr("", "")
class Ok : OW<Int>(1, listOf(1))
val u = OW(1, listOf(1))
