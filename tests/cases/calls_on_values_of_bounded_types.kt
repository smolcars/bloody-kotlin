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
