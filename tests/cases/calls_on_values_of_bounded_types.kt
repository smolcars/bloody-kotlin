// CASE: what Java returns for a type parameter with a bound
// FILE: J.java
public class J { public static <T> T same(T t) { return t; } }
// FILE: Main.kt
@JvmInline value class V(val n: Int) {
    operator fun get(i: Int) = n + i
    operator fun component1() = n
    operator fun plus(i: Int) = V(n + i)
    operator fun contains(i: Int) = i == n
    operator fun compareTo(o: V) = n.compareTo(o.n)
    fun shown() = "V$n"
}
fun V.twice() = n * 2
fun <T : V> value(t: T) {
    println(J.same(t).n)
    println(J.same(t)[1])
    val (a) = J.same(t)
    println(a)
    println(J.same(t) + 1)
    println(3 in J.same(t))
    println(J.same(t) > t)
    println(J.same(t).shown())
    println(J.same(t).twice())
    println(J.same(t)?.n)
}
fun <T : Int> number(t: T) {
    println(J.same(t) + 1)
    println(J.same(t)..5)
    for (i in J.same(t)..5) print(i)
    println(-J.same(t))
    println(J.same(t).toLong())
    println(J.same(t) > 2)
    println(J.same(t) in 1..3)
    println(J.same(t).coerceAtLeast(7))
}
fun <T : String> text(t: T) {
    println(J.same(t).length)
    println(J.same(t)[0])
    println(J.same(t) + "!")
    println(J.same(t).uppercase())
    for (c in J.same(t)) print(c)
    println()
}
fun <U : Char, T : U> char(t: T) {
    println(J.same(t) + 1)
    println(J.same(t).code)
}
fun main() {
    value(V(3))
    number(3)
    text("ab")
    char('a')
}
// CASE: null from Java for a type parameter with a bound
// FILE: J.java
public class J { public static <T> T none(T t) { return null; } }
// FILE: Main.kt
@JvmInline value class V(val n: Int) { fun shown() = "V$n" }
fun <T : V> value(t: T) = J.none(t).shown()
fun <T : Int> number(t: T) = J.none(t) + 1
fun <T : String> text(t: T) = J.none(t).length
fun fails(f: () -> Any?) = try { println(f()) } catch (e: NullPointerException) { println("null") }
fun main() {
    fails { value(V(1)) }
    fails { number(1) }
    fails { text("a") }
}
// CASE: a nullable value of a type parameter with a bound
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// FILE: J.java
public class J { public static <T> T same(T t) { return t; } }
// FILE: Main.kt
@JvmInline value class V(val n: Int)
fun <T : V> value(t: T?) = J.same(t).n
fun <T : Int> number(t: T?) = J.same(t) + 1
fun <T : String> text(t: T?) = J.same(t).length
fun <T : String?> any(t: T) = J.same(t).length
// CASE: extensions of Unit?
// FILE: Main.kt
fun Unit?.either() = "either $this"
fun Unit.unit() = "unit $this"
fun <T> same(t: T) = t
fun main() {
    println(Unit.either())
    println(main2().either())
    println(null.either())
    val u: Unit? = same(Unit)
    println(u.either())
    if (u != null) println(u.unit())
    println(u!!.unit())
    println(u?.unit())
    with(Unit) { println(either()); println(unit()) }
    with(u) { println(either()) }
}
fun main2() {}
// CASE: the streams of a String
// FILE: Main.kt
fun String.points(): List<Int> { val l = mutableListOf<Int>(); for (c in codePoints()) l.add(c); return l }
fun String.count(): Int = chars().sum()
fun main() {
    println("ab".points())
    println("ab".count())
    println("a".run { codePoints().findFirst().asInt })
}
// CASE: null from Java for a type parameter over a number or a Boolean
// FILE: Main.kt
fun <T : Int> next(q: java.util.Queue<T>): Any? { var p: T? = null; p = q.poll(); return p?.plus(1) }
fun <T : Int> next2(q: java.util.Queue<T>): Any? { val p = q.poll(); return p?.plus(1) }
fun <T : Int> next3(q: java.util.Queue<T>): Any? = q.poll()?.plus(1)
fun <T : Int> next4(q: java.util.Queue<T>): Any? = q.poll().plus(1)
fun <T : Int> next5(q: java.util.Queue<T>): Any? = q.poll() + 1
fun <T : Int> next6(q: java.util.Queue<T>): Any? = q.poll() ?: "none"
fun <T : Int> next7(q: java.util.Queue<T>): Any? = q.poll()?.let { it + 1 }
fun <T : Int> next8(q: java.util.Queue<T>): Any? = q.poll() == null
fun <T : String> s1(q: java.util.Queue<T>): Any? { var p: T? = null; p = q.poll(); return p?.plus(1) }
fun <T : String> s2(q: java.util.Queue<T>): Any? { val p = q.poll(); return p?.length }
fun <T : String> s3(q: java.util.Queue<T>): Any? = q.poll()?.length
fun <T : String> s4(q: java.util.Queue<T>): Any? = q.poll() ?: "none"
fun <T : UInt> u1(q: java.util.Queue<T>): Any? { var p: T? = null; p = q.poll(); return p?.inc() }
fun <T : UInt> u2(q: java.util.Queue<T>): Any? = q.poll()?.inc()
fun <T : UInt> u3(q: java.util.Queue<T>): Any? = q.poll() == null
fun <T : Number> n1(q: java.util.Queue<T>): Any? { var p: T? = null; p = q.poll(); return p?.toInt() }
fun <T : Boolean> b1(q: java.util.Queue<T>): Any? { var p: T? = null; p = q.poll(); return p?.not() }
fun <T : Boolean> b2(q: java.util.Queue<T>): Any? = !q.poll()
fun <T : Boolean> b3(q: java.util.Queue<T>): Any? = if (q.poll()) 1 else 2
fun show(n: String, f: () -> Any?) = println("$n: " + try { f() } catch (e: NullPointerException) { "NPE" })
fun i() = java.util.ArrayDeque<Int>()
fun s() = java.util.ArrayDeque<String>()
fun u() = java.util.ArrayDeque<UInt>()
fun i1() = java.util.ArrayDeque(listOf(1))
fun main() {
    show("1") { next(i()) }; show("2") { next2(i()) }; show("3") { next3(i()) }; show("4") { next4(i()) }; show("5") { next5(i()) }; show("6") { next6(i()) }; show("7") { next7(i()) }; show("8") { next8(i()) }
    show("1") { next(i1()) }; show("2") { next2(i1()) }; show("3") { next3(i1()) }; show("4") { next4(i1()) }; show("5") { next5(i1()) }; show("6") { next6(i1()) }; show("7") { next7(i1()) }; show("8") { next8(i1()) }
    show("s1") { s1(s()) }; show("s2") { s2(s()) }; show("s3") { s3(s()) }; show("s4") { s4(s()) }
    show("u1") { u1(u()) }; show("u2") { u2(u()) }; show("u3") { u3(u()) }
    show("n1") { n1(i()) }; show("b1") { b1(java.util.ArrayDeque<Boolean>()) }; show("b2") { b2(java.util.ArrayDeque<Boolean>()) }; show("b3") { b3(java.util.ArrayDeque<Boolean>()) }
}
// CASE: get of a map that is of another type too
// FILE: Main.kt
interface Look { operator fun get(k: CharSequence): String = "L" }
class LM : HashMap<String, Int>(), Look
class Own : HashMap<String, Int>() { operator fun get(i: Int) = "own$i" }
class Full : HashMap<String, Int>() { override fun get(key: String): Int = super.get(key) ?: 7 }
fun a(m: Look): String = if (m is LM) m[StringBuilder("a")] else ""
fun b(m: LM): String = m[StringBuilder("a")]
fun c(m: Own): String = m[1]
fun d(m: Full): Int = m["zz"]
fun e(m: Map<String, Int>): Int? = if (m is Look) m["zz"] else 0
fun main() { println(listOf(a(LM()), b(LM()), c(Own()), d(Full()), e(LM()))) }
// CASE: a value of a map that isn't there
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// FILE: Main.kt
interface Look { operator fun get(k: CharSequence): String = "L" }
class LM : HashMap<String, Int>(), Look
fun g(m: Map<String, Int>): Int = if (m is Look) m["zz"] else 0
fun h(m: Look): Int = if (m is Map<*, *>) (m as Map<String, Int>)["zz"] else 0
fun i(m: LM): Int = m["zz"]
fun j(m: Look): Int = if (m is LM) m["zz"] else 0
fun <T> k(m: T): Int where T : Look, T : Map<String, Int> = m["zz"]
class D(m: Map<String, Int>) : Map<String, Int> by m
fun l(m: D): Int = m["zz"]
class E : AbstractMap<String, Int>() { override val entries = emptySet<Map.Entry<String, Int>>() }
fun n(m: E): Int = m["zz"]
class F : AbstractMutableMap<String, Int>() {
    override val entries = mutableSetOf<MutableMap.MutableEntry<String, Int>>()
    override fun put(key: String, value: Int) = null
}
fun o(m: F): Int = m["zz"]
