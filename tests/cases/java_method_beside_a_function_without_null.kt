// CASE: bridges
// FILE: lib/JG.java
public interface JG<T> {
    default String p(T x) { return "J"; }
    default String q(T x, int y) { return "JQ"; }
    default Object r(T x) { return "JR"; }
    default String l(java.util.List<T> x) { return "JL"; }
    default String v(T... x) { return "JV"; }
    default <U> String w(U x, T y) { return "JW"; }
}
// FILE: lib/JC.java
public class JC<T> {
    public String p(T x) { return "C"; }
    protected String t(T x) { return "CT"; }
    public String ct(T x) { return t(x); }
}
// FILE: lib/Lib.kt
interface R : JG<Int?> { fun p(x: Int) = "R" }
abstract class D : JG<Int?> { fun p(x: Int) = "D" }
open class O : JG<Int?> { open fun p(x: Int) = "O" }
interface K<T> : JG<T?>
interface M<T> : JG<T>
interface P { fun p(x: Int): Any }
// FILE: Main.kt
class C : R
class E : D()
class F : O() { override fun p(x: Int) = "F" }
class G : K<Int> { fun p(x: Int) = "G" }
class I : M<Int?> { fun p(x: Int) = "I" }
interface L<T> : JG<T?>
class Q : L<Int> { fun p(x: Int) = "Q" }
class H : P, JG<Int?> { override fun p(x: Int) = "H" }
class A : JG<Int?> {
    fun q(x: Int, y: Int) = "q"
    fun r(x: Int): String = "r"
    fun l(x: List<Int>) = "l"
    fun v(vararg x: Int) = "v"
    fun <U> w(x: U, y: Int) = "w"
    private fun p(x: Int) = "p"
}
class S : JG<String?> { fun p(x: String) = "S" }
class T : JC<Int?>() { fun p(x: Int) = "T"; fun t(x: Int) = "t" }
class N : JC<Int?>() { fun p(x: Int) = 1 }

@Suppress("UNCHECKED_CAST")
fun main() {
    fun show(call: () -> Any?) = println(try { call() } catch (e: Throwable) { e.javaClass.name })
    for (x in listOf(C(), E(), F(), G(), H(), I(), Q(), object : JG<Int?> { fun p(x: Int) = "o" })) {
        val j = x as JG<Int?>
        show { j.p(1) }
        show { j.p(null) }
    }
    val a: JG<Int?> = A()
    println(a.p(1) + a.q(1, 2) + a.r(1) + a.l(listOf(1)) + a.v(1) + a.w("", 1))
    val s: JG<String?> = S()
    println(s.p(""))
    show { s.p(null) }
    val t: JC<Int?> = T()
    println(t.p(1) + t.ct(1))
    show { (N() as JC<Int?>).p(1) }
    for (c in listOf(R::class.java, D::class.java, O::class.java, C::class.java, F::class.java, G::class.java, H::class.java, I::class.java, Q::class.java, A::class.java, S::class.java, T::class.java, N::class.java)) {
        println(c)
        c.declaredMethods.filter { it.name != "access\$p\$jd" }.map { "$it" }.sorted().forEach(::println)
    }
}

// CASE: bridge_to_a_method_that_another_overrides
// REJECT: the same JVM signature
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
class A : JG<Int?> {
    fun p(x: Int) = "p"
    override fun p(x: Int?) = "q"
}
fun main() {}
