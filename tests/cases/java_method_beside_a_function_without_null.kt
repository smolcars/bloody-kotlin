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

// CASE: overridden_in_between
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: JK2.java
public class JK2<T> implements JG<T> { public String p(T x) { return "JK2"; } }
// FILE: JK3.java
public interface JK3<T> extends JG<T> { String p(T x); }
// FILE: JQ.java
public interface JQ<T> { default <U extends Number> String q(U x, T y) { return "JQ"; } default <U> String r(U x, T y) { return "JR"; } default <U extends Comparable<U>> String s(U x, T y) { return "JS"; } }
// FILE: Main.kt
open class K1 : JG<Int?> { override fun p(x: Int?) = "K" }
class C1 : K1() { fun p(x: Int) = "C" }
abstract class K2 : JG<Int?> { abstract override fun p(x: Int?): String }
class C2 : K2() { fun p(x: Int) = "C"; override fun p(x: Int?) = "C?" }
abstract class C2a : K2() { fun p(x: Int) = "C" }
interface K3 : JG<Int?> { override fun p(x: Int?) = "K" }
class C3 : K3 { fun p(x: Int) = "C" }
class C5 : K1(), JG<Int?> { fun p(x: Int) = "C" }
class C6 : JK2<Int?>() { fun p(x: Int) = "C" }
open class K7<T> : JG<T> { override fun p(x: T) = "K" }
class C7 : K7<Int?>() { fun p(x: Int) = "C" }
open class K8 : JG<Int?> { open fun p(x: Int) = "K" }
class C8 : K8() { override fun p(x: Int) = "C" }
open class K9 : JG<Int?>
class C9 : K9() { fun p(x: Int) = "C" }
abstract class C10 : JK3<Int?> { fun p(x: Int) = "C" }
class D1 : JQ<Int?> { fun <U : CharSequence> q(x: U, y: Int) = "D"; fun <U : CharSequence> r(x: U, y: Int) = "D"; fun <U : Comparable<U>> s(x: U, y: Int) = "D" }
class D2 : JQ<Int?> { fun <U : Number> q(x: U, y: Int) = "D"; fun <U> r(x: U, y: Int) = "D" ; fun <U : Any> s(x: U, y: Int) = "D"}
class D3 : JQ<Int?> { fun <U : Int> q(x: U, y: Int) = "D"; fun <U : Any> r(x: U, y: Int) = "D"; fun <U> s(x: U, y: Int) where U : Number, U : Comparable<U> = "D" }
fun main() {
    println((C1() as JG<Int?>).p(1) + (C3() as JG<Int?>).p(null) + (C5() as JG<Int?>).p(1) + (D1() as JQ<Int?>).q(1, 2))
    for (c in listOf(C1::class.java, C2::class.java, C2a::class.java, C3::class.java, C5::class.java, C6::class.java, C7::class.java, K8::class.java, C8::class.java, C9::class.java, C10::class.java, D1::class.java, D2::class.java, D3::class.java)) {
        println(c); try { c.declaredMethods.map { "  $it" }.sorted().forEach(::println) } catch (e: Throwable) { println(e) }
    }
}

// CASE: copy_from_an_interface_beside_the_bridge
// REJECT: the same JVM signature
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
interface K : JG<Int?> { override fun p(x: Int?) = "K" }
open class S : JG<Int?>
class A : JG<Int?>, K { fun p(x: Int) = "A" }
class B : S(), K { fun p(x: Int) = "B" }
fun main() {}

// CASE: interface_without_copies
// OPTIONS: -jvm-default=no-compatibility
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
interface K : JG<Int?> { override fun p(x: Int?) = "K" }
class A : JG<Int?>, K { fun p(x: Int) = "A" }
class C3 : K { fun p(x: Int) = "C" }
interface B<T> { fun p(x: T): Any = "B" }
class D : B<String?> { override fun p(x: String?): String = "D"; fun p(x: String): Any = "D2" }
fun main() { val x: JG<Int?> = A(); println(x.p(1)); println((C3() as JG<Int?>).p(1)) 
 for (c in listOf(A::class.java, C3::class.java, D::class.java)) c.declaredMethods.map { "$it" }.sorted().forEach(::println) }
