// The members of a value of a type parameter with several bounds are those of all of them: also for a call of the value, a loop over it, and code that has it as `this`.
open class V { fun v() = 1; val w = 2 }
interface P { fun p(): Int; val pp: Int get() = 10; fun Int.inP(): Int = this + 1; val Int.propP: Int get() = this * 2 }
interface Q { fun q(): Int; val qq: Int get() = 20; var qm: Int; operator fun invoke(): Int = 4; operator fun invoke(n: Int): Int = 4 + n; fun Int.inQ(): Int = this + 2; val Int.propQ: Int get() = this * 3; infix fun or(n: Int) = n + 5; operator fun plus(n: Int) = n + 6; operator fun contains(n: Int) = n == 1; operator fun get(n: Int) = n + 7 }
class Three : Iterator<Int> { var n = 0; override fun hasNext() = n < 3; override fun next() = ++n }
interface L { operator fun iterator(): Iterator<Int> = Three() }
class All : V(), P, Q, L { override fun p() = 100; override fun q() = 200; override var qm = 5 }
class Few : V(), Q, L { override fun q() = 300; override var qm = 6 }
fun <T> b1(x: T): Int where T : V, T : Q { if (x is P) return x() + x(1); return x() + x(2) }
fun <T> b2(x: T): Int where T : V, T : Q { if (x is P) return with(x) { q() + p() + v() + qq + pp + w + qm }; return with(x) { q() + v() + qq + w } }
fun <T> b3(x: T): Int where T : V, T : Q { if (x is P) return x.run { this.q() + 3.inQ() + 3.inP() + 3.propQ + 3.propP }; return x.run { 3.inQ() + 3.propQ } }
fun <T> b4(x: T): Int where T : V, T : L { var n = 0; for (i in x) n += i; if (x is P) { for (i in x) n += i }; return n }
fun <T> b5(x: T): Int where T : V, T : Q { with(x) { qm = 7; qm += 1; return qm } }
fun <T> b6(x: T): Int where T : V?, T : Q? { if (x is P) return with(x) { q() + p() + v() }; if (x != null) return with(x) { q() + v() }; return 0 }
fun <T> T.b7(): Int where T : V, T : Q { if (this is P) return q() + p() + v() + 3.inQ(); return q() + v() + this() + 3.inQ() }
fun <T, U : T> b8(x: U): Int where T : V, T : Q = with(x) { q() + v() + 3.inQ() } + x()
fun <T> b9(x: T): Int where T : V, T : Q = (x or 1) + (x + 2) + x[3] + (if (1 in x) 1 else 0)
fun <T> b10(x: T): Int where T : V, T : Q { if (x is P) return (x or 1) + (x + 2) + x[3] + (if (1 in x) 1 else 0); return 0 }
fun <T> b11(x: T): Int where T : V, T : List<Int> { var n = 0; for (i in x) n += i; if (x is P) { for (i in x) n += i; n += x.size }; return n }
fun <T> b12(x: T): String where T : CharSequence, T : Comparable<T> { var s = ""; for (c in x) s += c + "."; if (x is Any) { for (c in x) s += c }; return s + x.run { length } + x.run { compareTo(x) } }
fun <T> b13(x: T): Int where T : V, T : () -> Int { if (x is P) return x() + x.p(); return x() }
class F : V(), P, () -> Int { override fun p() = 1000; override fun invoke() = 50 }
class Ints(val l: List<Int>) : V(), P, List<Int> by l { override fun p() = 3; override fun hashCode() = 1; override fun equals(other: Any?) = false }
class Box<T>(val x: T) where T : V, T : Q { fun f(): Int = with(x) { q() + 3.inQ() } + x() + (if (x is P) x.run { p() + q() } else 0) }
interface G<A> { fun give(a: A): A = a; fun A.ext(): A = this; operator fun A.unaryMinus(): A = this }
class Gs : V(), G<String>, P { override fun p() = 1 }
fun <T> b14(x: T): String where T : V, T : G<String> { val s: String = with(x) { give("a") + "b".ext() + -"c" }; return s + if (x is P) with(x) { give("d") + "e".ext() + p() } else "" }
open class Its { operator fun iterator(): Iterator<Int> = Three(); operator fun invoke() = 9; fun Int.inIts() = this + 9; fun its() = 8; val propIts = 7 }
class PIts : Its(), P { override fun p() = 1 }
fun <T> b15(x: T): Int where T : P, T : Its { var n = x() + x.its() + x.propIts; for (i in x) n += i; with(x) { n += 1.inIts() + its() + propIts + this() + p() }; if (x is Any) for (i in x) n += i; return n }
fun <T> b16(x: T): Int where T : P, T : Its = x.run { var n = 0; for (i in this) n += i; for (i in x) n += i; n }
fun main() {
    val (a, f) = All() to Few()
    println(listOf(b1(a), b1(f), b2(a), b2(f), b3(a), b3(f), b4(a), b4(f), b5(a), b5(f), b6(a), b6(f), b6<Few?>(null), a.b7(), f.b7(), b8<Few, Few>(f), b9(a), b10(a), b10(f)))
    println(listOf(b11(Ints(listOf(1, 2, 3))), b12("abc"), b13(F()), Box(a).f(), Box(f).f(), b14(Gs()), b15(PIts()), b16(PIts())))
}
