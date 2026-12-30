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

// CASE: classes_without_copies
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
fun show(vararg cs: Class<*>) { for (c in cs) { println(c); c.declaredMethods.map { " $it" }.sorted().forEach(::println) } }
interface B<T> { fun p(x: T): String = "B" }
@JvmDefaultWithoutCompatibility interface BN<T> { fun p(x: T): String = "B" }
interface K : JG<Int?> { override fun p(x: Int?) = "K" }
@JvmDefaultWithoutCompatibility class A : B<String?> { fun p(x: String) = "A" }
@JvmDefaultWithoutCompatibility class A2 : JG<Int?>, K { fun p(x: Int) = "A" }
@JvmDefaultWithoutCompatibility open class A4 : B<Int?>
class A5 : A4() { fun p(x: Int) = "A" }
class A6 : B<Int?>
@JvmDefaultWithoutCompatibility interface I2 : B<List<String>> { fun p(x: List<Int>) = "I2" }
interface L : K { abstract override fun p(x: Int?): String }
abstract class A7 : JG<Int?>, L { fun p(x: Int) = "A" }
class A8 : A7() { override fun p(x: Int?) = "B" }
fun main() {
    println(A().p("x")); println((A() as B<String?>).p("x")); println(A2().p(1)); println((A2() as JG<Int?>).p(1)); println((A5() as B<Int?>).p(1))
    println(A8().p(1)); println((A8() as JG<Int?>).p(1))
    show(A::class.java, A2::class.java, A4::class.java, A5::class.java, A6::class.java, A7::class.java, A8::class.java)
}

// CASE: copies_from_interfaces_without_compatibility
// REJECT: the same JVM signature
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
@JvmDefaultWithoutCompatibility interface BN<T> { fun p(x: T): String = "B" }
@JvmDefaultWithoutCompatibility interface KN : JG<Int?> { override fun p(x: Int?) = "K" }
class A3 : BN<String?> { fun p(x: String) = "A" }
class A4 : JG<Int?>, KN { fun p(x: Int) = "A" }
fun main() { }

// CASE: classes_with_copies
// REJECT: the same JVM signature
// OPTIONS: -jvm-default=no-compatibility
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
interface B<T> { fun p(x: T): String = "B" }
interface K : JG<Int?> { override fun p(x: Int?) = "K" }
@JvmDefaultWithCompatibility interface BC<T> { fun p(x: T): String = "B" }
@JvmDefaultWithCompatibility class A1 : B<String?> { fun p(x: String) = "A" }
@JvmDefaultWithCompatibility class A2 : JG<Int?>, K { fun p(x: Int) = "A" }
fun main() { }

// CASE: interfaces_with_compatibility
// OPTIONS: -jvm-default=no-compatibility
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
fun show(vararg cs: Class<*>) { for (c in cs) { println(c); c.declaredMethods.map { " $it" }.sorted().forEach(::println) } }
@JvmDefaultWithCompatibility interface BC<T> { fun p(x: T): String = "B" }
@JvmDefaultWithCompatibility interface KC : JG<Int?> { override fun p(x: Int?) = "K" }
class A3 : BC<String?> { fun p(x: String) = "A" }
class A4 : JG<Int?>, KC { fun p(x: Int) = "A" }
fun main() { println(A3().p("x")); println((A3() as BC<String?>).p("x")); println((A4() as JG<Int?>).p(1)); show(A3::class.java, A4::class.java) }

// CASE: one_beside_a_kotlin_override
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
fun show(vararg cs: Class<*>) { for (c in cs) { println(c); c.declaredMethods.map { " $it" }.sorted().forEach(::println) } }
interface K : JG<Int?> { override fun p(x: Int?) = "K" }
interface K2 : K { fun p(x: Int) = "K2" }
class A : JG<Int?>, K2
interface K3 : K, JG<Int?>
open class A2 : K3 { open fun p(x: Int) = "A2" }
class A3 : A2() { override fun p(x: Int) = "A3" }
fun main() {
    for (x in listOf<JG<Int?>>(A(), A2(), A3())) { println(x.p(1)); println(x.p(null)) }
    println(A().p(1) + A2().p(1) + A3().p(1))
    show(K2::class.java, A::class.java, A2::class.java, A3::class.java)
}

// CASE: one_function_for_two_java_methods
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: JA.java
public interface JA<T> { String p(T x); }
// FILE: Main.kt
fun show(vararg cs: Class<*>) { for (c in cs) { println(c); c.declaredMethods.map { " $it" }.sorted().forEach(::println) } }
class A : JG<Int?>, JA<Int> { override fun p(x: Int) = "A" }
interface Q : JG<Int?>, JA<Int> { override fun p(x: Int) = "Q" }
class A2 : Q
class A3 : Q { override fun p(x: Int) = "A3" }
class A4 : Q, JG<Int?>
interface Q2 : JA<Int> { override fun p(x: Int) = "Q2" }
class A5 : Q2, JG<Int?> { override fun p(x: Int) = "A5" }
class A7(q: Q) : Q by q
fun main() {
    for (x in listOf<JA<Int>>(A(), A2(), A3(), A4(), A5(), A4())) { println(x.p(1)); println((x as JG<Int?>).p(1)) }
    println((A7(A2()) as JG<Int?>).p(1) + (A7(A2()) as JA<Int>).p(1) + (object : Q { } as JG<Int?>).p(1))
    show(A::class.java, A3::class.java, A5::class.java, A7::class.java)
}

// CASE: annotations_named_like_the_modes
// FILE: Main.kt
annotation class JvmDefaultWithoutCompatibility
interface I<T> { fun p(x: T) = "I" }
interface J : I<String> { override fun p(x: String) = "J" }
open class A : I<String>
@JvmDefaultWithoutCompatibility class B : A(), J
@JvmDefaultWithoutCompatibility interface K : I<String> { fun q() = "K" }
@JvmDefaultWithoutCompatibility @kotlin.jvm.JvmDefaultWithoutCompatibility class D : I<String?> { fun p(x: String) = "D" }
open class Base { annotation class JvmDefaultWithoutCompatibility }
class E : Base() {
    fun f(): I<String> {
        @JvmDefaultWithoutCompatibility class C : A(), J
        return C()
    }
}
fun main() {
    val b: I<String> = B()
    println(b.p("s"))
    @JvmDefaultWithoutCompatibility class C : A(), J
    val c: I<String> = C()
    println(c.p("s") + D().p("s") + (D() as I<String?>).p("s"))
    class L : Base() { @JvmDefaultWithoutCompatibility inner class M : A(), J }
    println((L().M() as I<String>).p("s") + E().f().p("s"))
    val o = object : Base() {
        @JvmDefaultWithoutCompatibility inner class M : A(), J
        fun f(): I<String> = M()
    }
    println(o.f().p("s"))
    println(Class.forName("K").declaredMethods.map { it.name }.sorted())
}

// CASE: modes_in_static_places
// FILE: Main.kt
interface I<T> { fun p(x: T) = "I" }
interface J : I<String> { override fun p(x: String) = "J" }
open class A : I<String>
open class P(val v: I<String>)
class ByDefault(val v: I<String> = run { @JvmDefaultWithoutCompatibility class C : A(), J; C() }) { annotation class JvmDefaultWithoutCompatibility }
class ByDefault2(val v: I<String> = run { @NoCopies class C : A(), J; C() }) { typealias NoCopies = kotlin.jvm.JvmDefaultWithoutCompatibility }
class InnerByDefault(val v: I<String> = run { class L { @NoCopies inner class C : A(), J }; L().C() }) { typealias NoCopies = kotlin.jvm.JvmDefaultWithoutCompatibility }
class ToSuper : P(run { @JvmDefaultWithoutCompatibility class C : A(), J; C() }) { annotation class JvmDefaultWithoutCompatibility }
enum class InEntry(val v: I<String>) {
    X(run { @JvmDefaultWithoutCompatibility class C : A(), J; C() });
    annotation class JvmDefaultWithoutCompatibility
}
open class Base { typealias NoCopies = kotlin.jvm.JvmDefaultWithoutCompatibility; annotation class JvmDefaultWithoutCompatibility }
fun main() {
    class L : Base() {
        @NoCopies inner class M : A(), J
        @JvmDefaultWithoutCompatibility inner class N : A(), J
    }
    val o: I<String> = @JvmDefaultWithoutCompatibility object : A(), J {}
    for (x in listOf(ByDefault().v, ByDefault2().v, InnerByDefault().v, ToSuper().v, InEntry.X.v, L().M(), L().N(), o)) println(x.p("") + x.javaClass.declaredMethods.size)
}

// CASE: annotation_in_a_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class A : B() { @JvmDefaultWithoutCompatibility class Nested; @Deprecated("") class Other }
open class B : A()
fun main() {}

// CASE: annotation_in_a_local_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
fun main() {
    class L {
        open inner class A : D.B() { @JvmDefaultWithoutCompatibility inner class Nested }
        inner class D { open inner class B : A() }
    }
}

// CASE: aliased_and_local_modes
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
typealias NoCopies = kotlin.jvm.JvmDefaultWithoutCompatibility
interface B<T> { fun p(x: T) = "B" }
interface K : JG<Int?> { override fun p(x: Int?) = "K" }
@NoCopies class A : B<String?> { fun p(x: String) = "A" }
class O { @NoCopies interface I { fun q() = "q" } }
object Mode { typealias NoCopies = kotlin.jvm.JvmDefaultWithoutCompatibility }
@Mode.NoCopies class A2 : B<String?> { fun p(x: String) = "A" }
fun main() {
    println(A().p("x") + (A() as B<String?>).p("x") + (A2() as B<String?>).p("x"))
    @JvmDefaultWithoutCompatibility class L : B<String?> {
        fun p(x: String) = "L"
        @JvmDefaultWithoutCompatibility inner class M : B<String?> { fun p(x: String) = "M" }
    }
    println(L().p("x") + (L() as B<String?>).p("x") + L().M().p("x") + (L().M() as B<String?>).p("x"))
    @NoCopies class L2 : JG<Int?>, K { fun p(x: Int) = "L2" }
    println(L2().p(1) + (L2() as JG<Int?>).p(1))
    println(Class.forName("O\$I").declaredClasses.size)
}

// CASE: copy_beside_the_java_method_without_defaults
// OPTIONS: -jvm-default=disable
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
interface N { fun p(x: Int) = "N" }
interface N2 : N, JG<Int?>
class A : N2 { override fun p(x: Int?) = "A" }
class A2 : N, JG<Int?> { override fun p(x: Int?) = "A2" }
class A3(n: N) : N by n, JG<Int?> { override fun p(x: Int?) = "A3" }
fun main() { for (x in listOf<JG<Int?>>(A(), A2(), A3(A()))) { println(x.p(1)); println(x.p(null)); println((x as N).p(1)) } }

// CASE: both_beside_the_java_method
// REJECT: the same JVM signature
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
class A : JG<Int?> {
  override fun p(x: Int?) = "A"
  fun p(x: Int) = "A2"
}
interface I : JG<String?> { override fun p(x: String?): String
  fun p(x: String): Any }
interface N : JG<Int?> { fun p(x: Int) = "N" }
interface N2 : N
class A2 : N2, JG<Int?> { override fun p(x: Int?) = "A" }
class A3 : N { override fun p(x: Int?) = "A" }
interface K : JG<Int?> { override fun p(x: Int?) = "K" }
class A4 : N, K
abstract class A5 : N, JG<Int?>
interface JK<T> : JG<T>
class A6 : JK<Int?>, N { override fun p(x: Int?) = "A" }
fun main() { }

// CASE: both_beside_the_java_method_without_defaults
// REJECT: the same JVM signature
// OPTIONS: -jvm-default=disable
// FILE: JG.java
public interface JG<T> { default String p(T x) { return "J"; } }
// FILE: Main.kt
class A : JG<Int?> {
  override fun p(x: Int?) = "A"
  fun p(x: Int) = "A2"
}
interface I : JG<String?> { override fun p(x: String?): String
  fun p(x: String): Any }
interface N : JG<Int?> { fun p(x: Int) = "N" }
interface N2 : N
class A2 : N2, JG<Int?> { override fun p(x: Int?) = "A" }
class A3 : N { override fun p(x: Int?) = "A" }
interface K : JG<Int?> { override fun p(x: Int?) = "K" }
class A4 : N, K
abstract class A5 : N, JG<Int?>
interface JK<T> : JG<T>
class A6 : JK<Int?>, N { override fun p(x: Int?) = "A" }
fun main() { }
