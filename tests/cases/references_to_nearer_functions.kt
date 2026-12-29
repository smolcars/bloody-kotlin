// CASE: before a property of the class or the file
fun <R> run2(f: () -> R) = f()
fun text(f: () -> String) = f()
fun number(f: () -> Int) = f()
fun top() = "function of the file"
val member = "property of the file"
val local = "property of the file"
class C {
    val local = "property"
    val top = "property"
    fun member() = "member"
    fun a(): String {
        fun local() = "local"
        val f = ::local
        val g: () -> String = ::local
        return run2(::local) + ", " + text(::local) + ", " + f() + ", " + g() + ", " + lazy(::local).value + ", " + run(::local)
    }
    fun b(): String {
        fun local() = "local"
        return with("text") { run2(::local) + ", " + run { text(::local) } } + ", " + this.run { text(::local) }
    }
    fun c() = run2(::top) + ", " + text(::top) + ", " + run2(::member) + ", " + text(::member) + ", " + run(::member)
    fun d(): Int {
        fun local() = 5
        val sum: Int = run2(::local)
        return sum + number(::local) + listOf(1).map { run2(::local) }.sum()
    }
    fun e() = with("text") { text(::member) + ", " + text(::top) + ", " + run2(::member) }
    val f = ::member
    inner class I { fun a() = text(::member) + ", " + text(::top) + ", " + text(::local) }
}
fun f(): String {
    fun local() = "local"
    return run2(::local) + ", " + text(::local) + ", " + text(::member)
}
fun main() {
    val c = C()
    println(c.a())
    println(c.b())
    println(c.c())
    println("${c.d()}, ${c.e()}, ${c.f()}, ${c.I().a()}")
    println(f())
}
// CASE: only where it fits
fun text(f: () -> String) = f()
fun text1(f: (Int) -> String) = f(1)
val member = "property of the file"
val other = "property of the file"
open class B { private val hidden = "hidden"; fun use() = hidden }
fun hidden() = "function of the file"
class C : B() {
    val local = "property"
    fun member(x: Int) = "member $x"
    fun other(x: Int = 7) = "other $x"
    fun a(): String {
        fun local(x: Int) = "local $x"
        return text(::local) + ", " + text1(::local)
    }
    fun b() = text(::member) + ", " + text1(::member) + ", " + text(::other)
    fun c() = text(::hidden)
}
fun main() {
    val c = C()
    println("${c.a()}, ${c.b()}, ${c.c()}")
}
// CASE: of objects and receivers
fun text(f: () -> String) = f()
val one = "property of the file"
val two = "property of the file"
class Receiver { fun one() = "of the receiver"; val three = "property of the receiver" }
class C {
    fun one() = "of the class"
    fun three() = "of the class"
    companion object { fun two() = "of the companion"; val four = "property of the companion" }
    fun four() = "of the class"
    fun a() = text(::one) + ", " + text(::two) + ", " + text(::four)
    fun b() = with(Receiver()) { text(::one) + ", " + text(::three) + ", " + text(::two) }
    class N { fun a() = text(::two) + ", " + text(::one) + ", " + text(::four) }
}
fun Receiver.c() = text(::one) + ", " + text(::three)
fun main() {
    println(C().a())
    println(C().b())
    println(C.N().a())
    println(Receiver().c())
}
// CASE: with their own types
fun <R> run2(f: () -> R) = f()
fun <T> id(x: T) = x
val two = "property of the file"
val four = "property of the file"
fun five() = "function of the file"
class C {
    companion object { fun two() = 2; val five = 5; private val three = 3 }
    val local = "property"
    fun four() = 4
    fun a(): Int {
        fun local() = 1
        val sum: Int = run2(::local) + run2(::two) + run2(::four) + run2(::five) + run2(::three)
        return sum + listOf(::local, ::two, ::four).sumOf { it() } + id(::local)()
    }
    class N { fun a() = run2(::two) + run2(::five) }
}
object O {
    fun two() = 20
    fun a() = run2(::two) + 1
}
fun main() { println("${C().a()}, ${C.N().a()}, ${O.a()}") }
// CASE: with a receiver
fun text(f: () -> String) = f()
fun <R> run2(f: () -> R) = f()
fun <T, R> on(t: T, f: (T) -> R) = f(t)
class X {
    fun f() = "member"
    fun g(i: Int) = "member $i"
    val p = "property"
    fun c(i: Int) = "member $i"
    private fun h() = "private"
    private val k = "private"
    companion object { fun c() = "of the companion"; val d = "property of the companion" }
}
val X.f: String get() = "extension property"
val X.g: String get() = "extension property"
val X.h: String get() = "extension property"
val X.v: String get() = "extension property"
val X.Companion.c: String get() = "extension property"
fun X.Companion.d() = "extension"
fun X.p() = "extension"
fun X.k() = "extension"
fun X.a() = text(::f) + ", " + run2(::f) + ", " + text(::g) + ", " + text(::p) + ", " + run(::f)
val List<Int>.first: String get() = "extension property"
fun main() {
    val x = X()
    println("${text(x::f)}, ${run2(x::f)}, ${on(x, X::f)}, ${(x::f)()}, ${(X::f)(x)}, ${listOf(X::f).map { it(x) }}")
    println("${text(x::g)}, ${run2(x::g)}, ${on(x, X::g)}, ${text(x::p)}, ${on(x, X::p)}")
    println("${text(x::h)}, ${on(x, X::h)}, ${text(x::k)}, ${on(x, X::k)}")
    println("${text(X::c)}, ${text(X::d)}, ${run2(X::c)}, ${run2(X::d)}")
    println(x.a() + ", " + with(x) { text(::f) + ", " + text(::g) + ", " + text(::k) } + ", " + on(listOf(1), List<Int>::first))
    fun X.v() = "local extension"
    fun X.f() = "local extension"
    println("${text(x::v)}, ${on(x, X::v)}, ${run2(x::v)}, ${text(x::f)}, ${with(x) { text(::v) }}")
}
// CASE: of a Java class
// FILE: J.java
public class J {
    public String name() { return "name()"; }
    public String getName() { return "getName()"; }
    public int size() { return 1; }
    public static String of() { return "static"; }
}
// FILE: Main.kt
fun text(f: () -> String) = f()
fun <R> run2(f: () -> R) = f()
fun <T, R> on(t: T, f: (T) -> R) = f(t)
class K : J() { fun a() = text(::name) + ", " + run2(::name) + ", " + text(::of) }
val J.size: Int get() = 9
val J.of: String get() = "extension property"
fun main() {
    val j = J()
    println("${text(j::name)}, ${run2(j::name)}, ${on(j, J::name)}, ${run2(j::size)}, ${on(j, J::size)}")
    println("${text(J::of)}, ${text(j::of)}, ${K().a()}")
}
