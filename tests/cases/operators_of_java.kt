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
