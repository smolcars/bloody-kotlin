// CASE: Kotlin classes that override Java methods with the names of operators
// FILE: lib/Amount.java
public interface Amount {
    Amount plus(int x);
    Amount minus(Amount x);
    boolean contains(int x);
    int compareTo(Amount x);
    int get(int i, String s);
    void set(int i, int x);
    void plusAssign(String s);
    Amount inc();
    Amount unaryMinus();
    int component1();
    String component2();
    int invoke(int... x);
    java.util.Iterator<String> iterator();
    Object getValue(Object o, Object property);
    int toInt();
    int rangeTo(int x);
}
// FILE: lib/lib.kt
class Count(var n: Int) : Amount {
    override fun plus(x: Int) = Count(n + x)
    override fun minus(x: Amount) = Count(n - x.toInt())
    override fun contains(x: Int) = x == n
    override fun compareTo(x: Amount) = n.compareTo(x.toInt())
    override fun get(i: Int, s: String) = i + n + s.length
    override fun set(i: Int, x: Int) { n = i * x }
    override fun plusAssign(s: String) { n += s.length }
    override fun inc() = Count(n + 1)
    override fun unaryMinus() = Count(-n)
    override fun component1() = n
    override fun component2() = "n$n"
    override fun invoke(vararg x: Int) = x.size + n
    override fun iterator() = listOf("a", "b").iterator()
    override fun getValue(o: Any?, property: Any?): Any = property.toString().length + n
    override fun toInt() = n
    override fun rangeTo(x: Int) = n * 100 + x
    override fun equals(other: Any?) = other is Count && other.n == n
    override fun hashCode() = n
}
// FILE: Main.kt
fun main() {
    var c = Count(5)
    println((c + 1).n)
    println((c - Count(2)).n)
    println(5 in c)
    println(c > Count(4))
    println(c[1, "ab"])
    c[2] = 7
    println(c.n)
    c += "abc"
    println(c.n)
    c++
    println((-c).n)
    val (a, b) = c
    println("$a $b ${c(1, 2, 3)} ${c..3} ${c == Count(18)}")
    for (x in c) println(x)
    val v by c
    println(v.toString().isNotEmpty())
}

// CASE: Java methods that only look like operators
// NAMES:
// ONLY OURS: Main.kt:11:24: VARARG_OUTSIDE_PARENTHESES
// ONLY OURS: Main.kt:12:27: VARARG_OUTSIDE_PARENTHESES
// ONLY JETBRAINS: Main.kt:11:17: OPERATOR_MODIFIER_REQUIRED
// ONLY JETBRAINS: Main.kt:12:17: OPERATOR_MODIFIER_REQUIRED
// FILE: lib/J.java
import kotlin.reflect.KProperty;
public class J {
    public J plus(int... x) { return this; }
    public J minus(int x) { return this; }
    public int contains(int x) { return 1; }
    public J inc() { return this; }
    public Object dec() { return this; }
    public Integer compareTo(J o) { return 0; }
    public int timesAssign(int x) { return 1; }
    public void divAssign(int x) { }
    public J mod(int x) { return this; }
    public int get(int... x) { return 1; }
    public void set(int x, int... y) { }
    public J not() { return this; }
    public J unaryMinus(int... x) { return this; }
    public static J unaryPlus() { return null; }
    public int component1() { return 1; }
    public int component2(int... x) { return 1; }
    public int component0() { return 1; }
    public J rangeUntil(int... x) { return this; }
    public J iterator() { return this; }
    public Boolean hasNext() { return true; }
    public int next() { return 1; }
    public int invoke(int... x) { return 1; }
}
// FILE: lib/K.java
import kotlin.reflect.KProperty;
public interface K {
    int getValue(Object o, KProperty<?> p);
    void setValue(Object o, KProperty<?> p, int v);
    K plus(int... x);
    K minus(int x);
    Boolean contains(int x);
    int compareTo(K o);
    boolean equals(String s);
}
// FILE: Main.kt
fun a01(j: J) = j + 1
fun a02(j: J) = j - 1
fun a03(j: J) = 1 in j
fun a04(k: J) { var j = k; j++ }
fun a05(k: J) { var j: Any = k; if (j is J) j-- }
fun a06(j: J) = j < j
fun a07(j: J) { j *= 1 }
fun a08(j: J) { j /= 1 }
fun a09(j: J) = j % 1
fun a10(j: J) = j[1]
fun a11(j: J) { j[1] = 2 }
fun a12(j: J) { j[1, 2] = 3 }
fun a13(j: J) = !j
fun a14(j: J) = -j
fun a15(j: J) = +j
fun a16(j: J) { val (a) = j }
fun a17(j: J) { val (a, b) = j }
fun a18(j: J) = j..<1
fun a19(j: J) { for (x in j) {} }
fun a20(j: J) = j(1)
abstract class C : K {
    override fun plus(vararg x: Int): K = this
    override fun minus(x: Int): C = this
    override fun contains(x: Int) = true
    override fun compareTo(o: K) = 1
}
fun b01(c: C) = c + 1
fun b02(c: C) = c - 1
fun b03(c: C) = 1 in c
fun b04(c: C) = c < c
fun b05(c: C) { var x by c; x = x + 1 }

// CASE: extensions beside Java methods that are no operators
// FILE: lib/J.java
public class J {
    public String plus(String... x) { return "member" + x.length; }
    public Boolean contains(int x) { return false; }
    public String minus(int x) { return "member"; }
}
// FILE: Main.kt
operator fun J.plus(x: String) = "extension $x"
operator fun J.contains(x: Int) = x > 1
operator fun J.minus(x: Int) = "extension $x"
fun main() {
    val j = J()
    println(j + "a")
    println(j.plus("a"))
    println("${2 in j} ${j.contains(2)}")
    println(j - 1)
}

// CASE: names of components
// NAMES:
class A {
    operator fun component0() = 1
    operator fun component01() = 1
    operator fun component99999999999999999999() = 1
    operator fun component() = 1
    operator fun component1x() = 1
}
operator fun String.component00() = 1
fun f(a: A) { val (x) = a }

// CASE: functions of Kotlin classes that lack the modifier
// NAMES:
// ONLY OURS: Main.kt:16:19: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:17:17: NONE_APPLICABLE
// ONLY JETBRAINS: Main.kt:17:17: OPERATOR_MODIFIER_REQUIRED
class J {
    fun contains(x: Int) = true
    fun compareTo(o: J): Int? = 0
    fun timesAssign(x: Int) = 1
    fun set(x: Int, vararg y: Int) { }
    operator fun component1() = 1
    fun component2(vararg x: Int) = 1
    fun rangeUntil(vararg x: Int): J = this
    fun plusAssign(x: String) {}
    fun set(x: String, y: Int) {}
    fun rangeTo(x: Int) = 1
}
fun a01(j: J) = 1 in j
fun a02(j: J) = j < j
fun a03(j: J) { j *= 1 }
fun a04(j: J) { j[1] = 2 }
fun a05(j: J) { j[1, 2] = 3 }
fun a06(j: J) { val (a, b) = j }
fun a07(j: J) = j..<1
fun a08(j: J) { j += "" }
fun a09(j: J) { j[""] = 2 }
fun a10(j: J) = j..1
fun a11(j: J) = 1 !in j
fun a12(j: J) { val (b) = j; val (_, d: Int, e) = j }
fun a13(j: J) { listOf(j).forEach { (a, b) -> } }
fun a14(j: J) { for ((a, b) in listOf(j)) { } }
fun a15(j: J) { when (1) { in j -> {}; !in j -> {} } }

// CASE: suspend operators that Java overrides
// FILE: lib/K.kt
interface K {
    suspend operator fun contains(x: Int): Boolean
    suspend operator fun compareTo(x: Int): Int
    suspend operator fun plusAssign(x: Int)
}
interface G<T> { suspend operator fun contains(x: T): Boolean }
interface I<T> { suspend operator fun hasNext(): Boolean; suspend operator fun next(): T; operator fun iterator(): I<T> }
// FILE: lib/J.java
import kotlin.coroutines.Continuation;
public class J implements K {
    public Object contains(int x, Continuation<? super Boolean> c) { return x == 1; }
    public Object compareTo(int x, Continuation<? super Integer> c) { return x; }
    public Object plusAssign(int x, Continuation<? super kotlin.Unit> c) { System.out.println(x); return kotlin.Unit.INSTANCE; }
}
// FILE: lib/Below.java
public class Below extends J { public Object contains(int x, kotlin.coroutines.Continuation<? super Boolean> c) { return x == 2; } }
// FILE: lib/Texts.java
public class Texts implements G<String> { public Object contains(String x, kotlin.coroutines.Continuation<? super Boolean> c) { return x.isEmpty(); } }
// FILE: lib/Two.java
import kotlin.coroutines.Continuation;
public class Two implements I<Integer> {
    int n;
    public Object hasNext(Continuation<? super Boolean> c) { return n < 2; }
    public Object next(Continuation<? super Integer> c) { return n++; }
    public Two iterator() { return this; }
}
// FILE: Main.kt
import kotlin.coroutines.*
class Own : J() { override suspend fun compareTo(x: Int) = 7 }
suspend fun of(j: J) {
    println("${j > 1} ${1 in j} ${1 !in j}")
    j += 4
    println(when (1) { in j -> "in"; else -> "out" })
}
suspend fun others() {
    println("${"" in Texts()} ${"a" in Texts()}")
    for (x in Two()) println(x)
}
fun main() {
    suspend { of(J()); of(Below()); of(Own()); others() }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
}

// CASE: suspend functions of Java that override none of Kotlin's
// NAMES:
// FILE: lib/K.kt
interface K<T> { suspend fun contains(x: Int): Boolean?; suspend fun compareTo(x: Int): T }
// FILE: lib/U.java
import kotlin.coroutines.Continuation;
public class U {
    public Object contains(int x, Continuation<? super Boolean> c) { return true; }
    public Object plus(int x, Continuation<? super Integer> c) { return 1; }
    public Object compareTo(int x, Continuation<Integer> c) { return 1; }
}
// FILE: Main.kt
suspend fun f(u: U) { println(1 in u) }
suspend fun g(u: U) { println(u + 1) }
suspend fun h(u: U) { println(u > 1) }

// CASE: steps that return the receiver
// FILE: lib/L.java
public abstract class L<T extends L<T>> { public int n; public abstract T inc(); public abstract T dec(); }
// FILE: lib/A.java
public class A extends L<A> { public A inc() { n++; return this; } public A dec() { n--; return this; } }
// FILE: lib/V.java
public class V { public int n; public V inc(int... x) { n++; return this; } }
// FILE: lib/B.java
public class B<T> { public int n; public B<T> inc() { n++; return this; } public Sub<T> dec() { return new Sub<T>(); } }
// FILE: lib/Sub.java
public class Sub<T> extends B<T> { }
// FILE: lib/C.java
public interface C { int n(); D inc(); }
// FILE: lib/D.java
public class D implements C { int n; public int n() { return n; } public D inc() { n++; return this; } }
// FILE: Main.kt
fun a(x: L<*>) { var y = x; y++; ++y; y-- }
fun <T : L<T>> b(x: L<T>) { var y = x; y++ }
fun main() {
    val a = A(); a(a); b(a); println(a.n)
    var v = V(); v++; ++v; println(v.n)
    var b = B<String>(); b++; println(b.n); b--; println(b.n)
    var c: C = D(); ++c; c++; println(c.n())
}

// CASE: steps that return something else
// NAMES:
// FILE: lib/W.java
public class W { public String inc() { return ""; } public Comparable<String> dec() { return ""; } }
// FILE: lib/X.java
public class X { public W inc() { return null; } public Object dec() { return this; } }
// FILE: lib/B.java
public class B<T> { public B<String> inc() { return null; } public B<? extends T> dec() { return this; } }
// FILE: lib/R.java
public class R<T> { public R inc() { return this; } }
// FILE: lib/S.java
public class S<T extends Number, U extends S<T, U>> { public T inc() { return null; } public U dec() { return null; } }
// FILE: Main.kt
fun a(x: W) { var y: Any = x; if (y is W) y++ }
fun b(x: W) { var y: Any = x; if (y is W) y-- }
fun c(x: X) { var y: Any = x; if (y is X) y++ }
fun d(x: X) { var y: Any = x; if (y is X) --y }
fun e(x: B<String>) { var y = x; y++ }
fun f(x: B<out String>) { var y = x; y-- }
fun g(x: R<String>) { var y = x; y++ }
fun h(x: S<Int, *>) { var y = x; y++ }
fun i(x: S<Int, *>) { var y = x; y-- }

// CASE: the properties that delegates of Java take
// NAMES:
// FILE: lib/S.java
public class S<T> { public T getValue(Object o, kotlin.reflect.KProperty<T> p) { return null; } }
// FILE: lib/S1.java
public class S1 { public <T> T getValue(Object o, kotlin.reflect.KProperty<T> p) { return null; } }
// FILE: lib/S2.java
public class S2 { public String getValue(Object o, kotlin.reflect.KProperty<String> p) { return ""; } }
// FILE: lib/S3.java
public class S3 { public String getValue(Object o, kotlin.reflect.KProperty<Object> p) { return ""; } }
// FILE: lib/S4.java
public class S4 { public String getValue(Object o, kotlin.reflect.KCallable<? extends Object> p) { return ""; } }
// FILE: Main.kt
class A { val a: String by S<String>() }
class A1 { val a: String by S1() }
class A2 { val a: String by S2() }
class A3 { val a: String by S3() }
class A4 { val a: String by S4() }
class Own { fun <T> getValue(o: Any?, p: kotlin.reflect.KProperty<T>): T = TODO() }
class A5 { val a: String by Own() }
class A6 { val a: String by Any() }
fun Any.getValue(o: Any?, p: kotlin.reflect.KProperty<*>): Int = 1

// CASE: a provideDelegate that takes the property of a String
// FILE: lib/P.java
import kotlin.reflect.KProperty;
public class P {
    public String getValue(Object o, KProperty<?> p) { return "P"; }
    public String provideDelegate(Object o, KProperty<String> p) { return "S"; }
}
// FILE: Main.kt
class A { val a by P() }
fun main() { val b by P(); println(A().a + b) }

// CASE: extensions of another bound beside members without the modifier
// FILE: lib/J.java
public class J { public Boolean contains(int x) { return false; } public String plus(String... x) { return "member"; } }
// FILE: Main.kt
interface Un
class JU : J(), Un
open class K { fun plus(x: String) = "member"; fun minus(x: String) = "member" }
class KU : K(), Un
operator fun <T : Un> T.contains(x: Int) = true
operator fun <T : Un> T.plus(x: String) = "ext"
infix fun <T : Un> T.minus(x: String) = "ext"
fun <T> bounds(j: T) where T : J, T : Un = "${1 in j} ${j + "a"}"
fun <T> second(j: T) where T : Un, T : J = "${1 in j} ${j + "a"}"
fun cast(j: J) = if (j is Un) "${1 in j} ${j + "a"}" else ""
fun <T> ofKotlin(k: T) where T : K, T : Un = "${k + "a"} ${k minus "a"} ${k.minus("a")}"
fun castOfKotlin(k: K) = if (k is Un) "${k + "a"} ${k minus "b"} ${k.plus("a")}" else ""
fun main() {
    println(bounds(JU()))
    println(second(JU()))
    println(cast(JU()))
    println(ofKotlin(KU()))
    println(castOfKotlin(KU()))
}

// CASE: results of contains that aren't a Boolean
// NAMES:
// FILE: lib/N.java
public class N { public java.math.BigInteger contains(int x) { return null; } }
// FILE: Main.kt
class K { fun contains(x: Int): Boolean? = true }
class L { fun contains(x: Int) = 1 }
class M { fun contains(x: Int) = M(); operator fun not() = true }
class O { fun contains(x: Int): Nothing = TODO() }
fun a(j: K) { val b = 1 in j; val c = 1 !in j; when (1) { in j -> {}; !in j -> {} } }
fun b(j: L) { val b = 1 in j; val c = 1 !in j; when (1) { in j -> {}; !in j -> {} } }
fun c(j: M) { val b = 1 in j; val c = 1 !in j; when (1) { in j -> {}; !in j -> {} } }
fun d(j: N) { val b = 1 in j; val c = 1 !in j; when (1) { in j -> {}; !in j -> {} } }

// CASE: places of errors about the modifier
// NAMES:
class J { fun plusAssign(x: Int) {}; fun component1() = 1; fun component2() = 2 }
fun a(j: J) { (j) += 1; ((j)) += 1; j += 1 }
fun b(j: J) { val (@Suppress("x") a, b) = j }
fun c(j: J) { for ((@Suppress("x") a, b) in listOf(j)) { } }

// CASE: the operator inv
class A { operator fun inv() = 1 }
fun main() { println(A().inv()) }

// CASE: results that a library's overrides take from what they override
// FILE: lib/org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: lib/N.java
import org.jetbrains.annotations.NotNull;
public interface N { @NotNull Boolean contains(int x); @NotNull Integer compareTo(int x); @NotNull Boolean hasNext(); int next(); }
// FILE: lib/N2.java
public class N2 implements N {
    int n;
    public Boolean contains(int x) { return true; }
    public Integer compareTo(int x) { return 1; }
    public Boolean hasNext() { return n < 2; }
    public int next() { return n++; }
    public N2 iterator() { return this; }
}
// FILE: lib/lib.kt
interface Base<T> { fun contains(x: Int): T; fun compareTo(x: Int): T }
interface KI : Base<Boolean> { override operator fun contains(x: Int): Boolean }
interface KC : Base<Int> { override operator fun compareTo(x: Int): Int }
interface KG<T> { operator fun contains(x: T): Boolean; operator fun compareTo(x: T): Int }
// FILE: lib/JI.java
public class JI implements KI { public Boolean contains(int x) { return x == 1; } public Boolean compareTo(int x) { return true; } }
// FILE: lib/JC.java
public class JC implements KC { public Integer compareTo(int x) { return x; } public Integer contains(int x) { return 1; } }
// FILE: lib/JG.java
public class JG implements KG<String> { public boolean contains(String x) { return x.isEmpty(); } public int compareTo(String x) { return x.length(); } }
// FILE: Main.kt
class K : N2() { override fun contains(x: Int) = x == 2; override fun hasNext() = false }
class D(j: KI) : KI by j
fun main() {
    val n = N2()
    println("${1 in n} ${n > 1}")
    for (x in n) println(x)
    println("${1 in JI()} ${2 !in JI()} ${JC() > 1} ${"" in JG()} ${JG() > "a"} ${2 in K()} ${1 in D(JI())}")
    for (x in K()) println(x)
}

// CASE: results that overrides in Java sources take from what they override
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: N.java
import org.jetbrains.annotations.NotNull;
public interface N { @NotNull Boolean contains(int x); @NotNull Integer compareTo(int x); @NotNull Boolean hasNext(); int next(); }
// FILE: N2.java
public class N2 implements N {
    int n;
    public Boolean contains(int x) { return true; }
    public Integer compareTo(int x) { return 1; }
    public Boolean hasNext() { return n < 2; }
    public int next() { return n++; }
    public N2 iterator() { return this; }
}
// FILE: JI.java
public class JI implements KI { public Boolean contains(int x) { return x == 1; } public Boolean compareTo(int x) { return true; } }
// FILE: Sus.java
import kotlin.coroutines.Continuation;
public class Sus implements KS {
    public Object contains(int x, Continuation<? super Boolean> c) { return x == 1; }
    public Object compareTo(int x, Continuation<? super Integer> c) { return x; }
    public Object plusAssign(int x, Continuation<? super kotlin.Unit> c) { System.out.println(x); return kotlin.Unit.INSTANCE; }
    public Object plus(int x, Continuation<? super String> c) { return "p" + x; }
}
// FILE: Main.kt
import kotlin.coroutines.*
interface Base<T> { fun contains(x: Int): T; fun compareTo(x: Int): T }
interface KI : Base<Boolean> { override operator fun contains(x: Int): Boolean }
interface KS { suspend operator fun contains(x: Int): Boolean; suspend operator fun compareTo(x: Int): Int; suspend operator fun plusAssign(x: Int) }
class K : N2() { override fun contains(x: Int) = x == 2; override fun hasNext() = false }
suspend fun f(s: Sus) {
    println("${1 in s} ${2 !in s} ${s > 1} ${(s + 3).length}")
}
suspend fun g(s: KS) { s += 3; println(1 in s) }
fun main() {
    val n = N2()
    println("${1 in n} ${n > 1} ${1 in JI()} ${2 in K()}")
    for (x in n) println(x)
    suspend { f(Sus()); g(Sus()) }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
}

// CASE: nullable results that overrides take from what they override
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations;
public @interface Nullable {}
// FILE: N.java
import org.jetbrains.annotations.*;
public class N {
    public @NotNull N inc() { return this; }
    public @Nullable N dec() { return this; }
    public @Nullable Boolean contains(int x) { return true; }
    public @Nullable Integer compareTo(int x) { return 1; }
}
// FILE: N2.java
public class N2 extends N {
    public N2 inc() { return this; }
    public N2 dec() { return this; }
    public Boolean contains(int x) { return true; }
    public Integer compareTo(int x) { return 1; }
}
// FILE: Main.kt
class K : N2() { override fun dec() = K(); override fun inc() = K() }
fun a(n: N) { var x = n; x++; x-- }
fun b(n: N2) { var x = n; x++; x--; 1 in n; n > 1 }
fun c(n: K) { var x = n; x++; x-- }

// CASE: steps of Java that return a Kotlin class of the program
// FILE: J.java
public class J {
    public int n;
    public K inc() { K k = new K(); k.n = n + 1; return k; }
    public M dec() { M m = new M(); m.n = n - 1; return m; }
}
// FILE: M.java
public class M extends K { }
// FILE: Main.kt
open class K : J()
fun main() {
    var j = J()
    j++
    println(j.n)
    j--
    println("${j.n} ${j is M}")
}

// CASE: steps of generic Java classes
// NAMES:
// FILE: Raw.java
public class Raw<T> { public RawSub inc() { return new RawSub(); } public RawSub<T> dec() { return null; } }
// FILE: RawSub.java
public class RawSub<T> extends Raw<T> {}
// FILE: Str.java
public class Str<T> { public Strs inc() { return new Strs(); } public Str<String> dec() { return null; } }
// FILE: Strs.java
public class Strs extends Str<String> {}
// FILE: In.java
public class In<T> {
    public class Inner { public Inner inc() { return this; } public In<T>.Inner dec() { return this; } }
    public class Generic<U> { public Generic<U> inc() { return this; } }
}
// FILE: Main.kt
fun a(r: Raw<String>) { var x = r; x++; x-- }
fun b(r: Raw<*>) { var x = r; x++ }
fun c(r: Raw<Any?>) { var x = r; x++; x-- }
fun d(r: Str<String>) { var x = r; x++; x-- }
fun e(r: Str<Int>) { var x = r; x++ }
fun f() { var i = In<String>().Inner(); i++; i--; var g = In<String>().Generic<Int>(); g++ }

// CASE: a step whose type parameters are the bounds of each other
// NAMES:
// FILE: C.java
public class C { public <T extends U, U extends T> T inc() { return null; } public C dec() { return this; } }
// FILE: Main.kt
fun f(c: C) { var x = c; x--; c.inc() }
// CASE: operators beside functions that lack the modifier
// FILE: J.java
public class J {
    public int v;
    public J plus(int x) { J j = new J(); j.v = v + x; return j; }
    public J plusAssign(int x) { return this; }
    public Object compareTo(int x) { return ""; }
    public int compareTo(long x) { return 1; }
    public String contains(int x) { return ""; }
    public boolean contains(long x) { return true; }
}
// FILE: Main.kt
class K(val v: Int) {
    operator fun plus(x: Int) = K(v + x)
    fun plusAssign(x: Int) = 1
    fun minus(x: Int) = "no"
    operator fun minus(x: Long) = "yes"
}
fun main() {
    var j = J()
    j += 5
    println("${j.v} ${j < 1} ${1 in j}")
    var k = K(1)
    k += 2
    val all = arrayOf(k)
    all[0] += 3
    val list = mutableListOf(k)
    list[0] += 4
    println("${k.v} ${all[0].v} ${list[0].v} ${k - 1}")
}

// CASE: a delegate of Java that takes the property of a supertype of String
// FILE: J.java
public class J { public String getValue(Object o, kotlin.reflect.KProperty<? super String> p) { return p.getName(); } }
// FILE: Main.kt
fun main() { val s by J(); println(s) }

// CASE: an extension not on what a contains without the modifier returns
// NAMES:
class Z { fun contains(x: Int) = Z() }
operator fun Z.not() = true
fun f(z: Z) = 1 !in z
fun g(z: Z): String = 1 !in z

// CASE: operators of a library's interface with results that are boxed on the JVM
// FILE: lib/lib.kt
interface Base<T> { fun contains(x: Int): T; fun compareTo(x: Int): T; fun other(x: Int): T }
interface KI : Base<Boolean> { override operator fun contains(x: Int): Boolean }
interface KC : Base<Int> { override operator fun compareTo(x: Int): Int; override fun other(x: Int): Int }
interface KU : Base<Unit> { override fun other(x: Int) }
abstract class Counts : Iterator<Int> { abstract override fun next(): Int; override fun hasNext() = true }
// FILE: Main.kt
class C(val n: Int) : KC, Counts() {
    override fun compareTo(x: Int) = n - x
    override fun contains(x: Int) = n
    override fun other(x: Int) = n + x
    override fun next() = n
}
class I : KI { override fun contains(x: Int) = x == 1; override fun compareTo(x: Int) = true; override fun other(x: Int) = false }
class U : KU { override fun contains(x: Int) {}; override fun compareTo(x: Int) {}; override fun other(x: Int) {} }
class D(c: KC) : KC by c
fun <T : KC> generic(c: T): Int = c.other(1) + c.compareTo(2)
fun main() {
    val c: KC = C(5)
    println("${c > 1} ${c <= 4} ${c.compareTo(1).toLong() + 1} ${c.other(2) + c.other(3)}")
    val x = c.other(1)
    val y: Any = c.other(1)
    val z: Int? = c.other(1)
    println("$x $y $z ${x == z} ${listOf(c.other(4), 1).max()}")
    val i: KI = I()
    println("${1 in i} ${2 !in i} ${if (i.contains(1)) "yes" else "no"} ${when (2) { in i -> "in"; else -> "out" }}")
    println(D(c).other(1) + D(c).compareTo(1))
    println(generic(c))
    val u: KU = U()
    println(u.other(1))
    val counts: Counts = C(7)
    var sum = counts.next()
    sum += counts.next()
    println(sum)
    println(c::other.invoke(3) + KC::other.invoke(c, 4))
}
