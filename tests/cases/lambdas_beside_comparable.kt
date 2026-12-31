// A lambda converts to no `Comparable` or `Annotation` of Kotlin's, so a call means another function. It converts to Java's interfaces and to fun interfaces.

// CASE: other functions
class M { fun take(x: Comparable<Long>) = "member"; fun mark(x: Annotation) = "member" }
fun M.take(x: () -> Int) = "extension ${x()}"
fun M.mark(x: () -> Class<*>) = "extension ${x().simpleName}"
fun ranked(x: Comparable<Long>) = "comparable"
fun ranked(x: Runnable) = "runnable"
fun any(x: Comparable<Long>) = "comparable"
fun any(x: Any) = "any"
fun function(x: Comparable<Long>) = "comparable"
fun function(x: (Long) -> Int) = "function ${x(4)}"
fun main() {
    val f: (Long) -> Int = { 3 }
    println(M().take { 1 }); println(M().mark { Deprecated::class.java })
    println(ranked { 1 }); println(any({ 1 })); println(any(f)); println(function { 2 }); println(function(f))
    println(ranked(1L)); println(any(1L))
}

// CASE: function values beside a member
class M { fun take(p: String = "", f: Comparable<Long>) = "member"; fun mark(p: String = "", f: Annotation) = "member" }
fun taken(take: M.(() -> Int) -> String) = M().take { 1 }
fun marked(mark: M.(() -> Class<*>) -> String) = M().mark { Deprecated::class.java }
fun repeat(times: Long, p: String = "own", f: Comparable<Long>) { println("$p $times") }
fun main() { println(taken { "value" }); println(marked { "value" }); repeat(run { 2 }) { 1 }; repeat(3L, f = 1L) }

// CASE: interfaces of Java and fun interfaces
// FILE: JC.java
public interface JC extends Comparable<Long> { }
// FILE: J.java
public class J {
    public static int take(JC x) { return x.compareTo(5L); }
    public static <T extends Comparable<T>> int both(T a, T b) { return a.compareTo(b); }
    public static String run(java.util.function.Supplier<String> x) { return x.get(); }
}
// FILE: Main.kt
fun interface Rank : Comparable<Long>
fun interface Own<T> { fun of(x: T): Int }
typealias Ranked = java.lang.Comparable<Long>
fun own(x: Own<Long>) = x.of(5)
fun rank(x: Rank) = x.compareTo(5)
fun java(x: java.lang.Comparable<Long>) = x.compareTo(5)
fun ranked(x: Ranked) = x.compareTo(5)
fun kept(x: JC) = x.compareTo(5)
fun ten(x: Long) = x.toInt() * 10
fun main() {
    val f: (Long) -> Int = { it.toInt() + 3 }
    println(own { it.toInt() }); println(own(f)); println(own(::ten)); println(own(run { { 7 } }))
    println(rank { it.toInt() + 1 }); println(rank(f)); println(rank(::ten)); println(Rank { 8 }.compareTo(1))
    println(java { it.toInt() + 2 }); println(java(f)); println(java(::ten)); println(ranked { 9 })
    println(kept { it.toInt() + 4 }); println(J.take { it.toInt() + 5 }); println(J.take(f)); println(JC(::ten).compareTo(2))
    println(J.both(1, 2)); println(J.run { "supplied" })
    println(listOf(2, 1).sortedWith { a, b -> a - b }); AutoCloseable { println("closed") }.use { println("used") }
}

// CASE: interfaces made by Java's names
fun main() {
    println(java.lang.Comparable<Long> { it.toInt() + 1 }.compareTo(2))
    val f: (Long) -> Int = { 3 }
    println(java.lang.Comparable<Long>(f).compareTo(2)); println(java.lang.Comparable<Long>(Long::toInt).compareTo(4))
    val x = java.lang.Comparable { a: Long -> 5 }; println(x.compareTo(1))
    println(java.lang.annotation.Annotation { Deprecated::class.java }.annotationType().simpleName)
    val y: java.lang.Comparable<Long> = java.lang.Comparable<Long> { 6 }; println(y.compareTo(1))
}

// CASE: Java's interface imported
import java.lang.Comparable
fun take(x: Comparable<Long>) = x.compareTo(2)
fun main() { println(Comparable<Long> { it.toInt() + 1 }.compareTo(2)); println(take { 3 }); println(take(Comparable { 4 })) }

// CASE: Java's interfaces imported by other names
import java.lang.Comparable as C
import java.lang.annotation.Annotation as A
fun take(x: C<Long>) = x.compareTo(2)
fun main() { println(C<Long> { it.toInt() + 1 }.compareTo(2)); println(take { 3 }); println(A { Deprecated::class.java }.annotationType().simpleName) }

// CASE: Java's Iterable
fun main() { for (i in java.lang.Iterable<Int> { listOf(1, 2).iterator() }) println(i) }

// CASE: Java's interfaces imported with a star
import java.lang.*
import java.lang.annotation.*
fun main() { println(Comparable<Long> { 3 }.compareTo(2L)); println(Annotation { Deprecated::class.java }.annotationType().simpleName); for (i in Iterable<Int> { mutableListOf(1).iterator() }) println(i) }
