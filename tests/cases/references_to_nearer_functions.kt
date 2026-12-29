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
// CASE: before extensions of receivers further out
fun text(f: () -> String) = f()
fun <R> run2(f: () -> R) = f()
class X
val X.foo: String get() = "ext property of X"
fun X.bar() = "ext function of X"
class C {
    fun foo() = "member of C"
    val bar = "property of C"
    fun a() = with(X()) { text(::foo) + ", " + run2(::foo) }
    fun b() = with(X()) { text(::bar) + ", " + run2(::bar) }
}
class C2 {
    companion object { fun foo() = "companion"; val bar = "companion prop" }
    fun a() = text(::foo) + ", " + run2(::foo)
    fun b() = text(::bar) + ", " + run2(::bar)
}
val C2.foo: String get() = "ext property"
fun C2.bar() = "ext function"
class C3 { val v = "property of C3"; val w = "property w"; val z = "z"
    fun a(): String {
        fun C3.v() = "local ext C3"
        fun X.w() = "local ext X"
        fun Int.z() = "local ext Int"
        return text(::v) + ", " + run2(::v) + ", " + with(X()) { text(::w) + ", " + run2(::w) + ", " + text(::v) } + ", " + text(::z) + ", " + run2(::z) }
}
class V { val v = "property of V" }
class C4 { fun a(): String {
    fun C4.v() = "local ext C4"
    return with(V()) { text(::v) + ", " + run2(::v) } } }
class C5 { fun foo() = "member C5"; fun a() = text(::foo) }
val C5.foo: String get() = "ext prop"
fun C5.sin() = "ext fun"; val sin = "file prop"
class C6 { fun a() = C5().run { text(::sin) + ", " + run2(::sin) } }
fun main() { println(C().a()); println(C().b()); println(C2().a()); println(C2().b()); println(C3().a()); println(C4().a()); println(C5().a()); println(C6().a()) }
// CASE: with companions of superclasses before the class outside
fun text(f: () -> String) = f()
fun <R> run2(f: () -> R) = f()
open class P { companion object { val foo = "companion of P"; fun bar() = "companion of P"; val baz = "companion of P" } }
class Out {
    fun foo() = "Out"; val bar = "Out"; fun nest() = "Out"; val inn = "Out"
    inner class In : P() { fun a() = text(::foo) + ", " + run2(::foo) + ", " + text(::bar) + ", " + run2(::bar) }
    fun b() = object : P() { fun a() = text(::foo) + ", " + text(::bar) }.a()
    fun c() = with(P()) { text(::foo) + ", " + text(::bar) }
    inner class Q { fun a() = text(::cc) + ", " + run2(::cc) + ", " + text(::dd) + ", " + run2(::dd) }
    companion object { fun cc() = "companion of Out"; val dd = "companion of Out" }
}
val cc = "file"; fun dd() = "file"
open class S { fun foo() = "S"; val bar = "S" }
class T : S() { companion object { val foo = "companion of T"; fun bar() = "companion of T" }; fun a() = text(::foo) + ", " + text(::bar) }
object Ob { val foo = "Ob"; class N { fun a() = text(::foo) + ", " + text(::bar) }; fun bar() = "Ob" }
val bar = "file"
class U { val foo = "U"; fun bar() = "U"; companion object { fun foo() = "companion of U"; val bar = "companion of U"; fun a() = text(::foo) + ", " + text(::bar) } }
fun main() { println(Out().In().a()); println(Out().b()); println(Out().c()); println(Out().Q().a()); println(T().a()); println(Ob.N().a()); println(U.a()) }
// CASE: that fit only without suspend and by their result
fun text(f: () -> String) = f()
val load = "file"
val foo = "file"
val opt = "file"
val gen = "file"
val num = "file"
val two = "file"
class C {
    suspend fun load() = "suspend"
    fun foo(vararg x: Int) = 1
    fun opt(x: Int = 1) = 2
    fun <T> gen(x: T) = "gen"
    fun num() = 5
    fun two(vararg x: Int) = "vararg"
    fun a() = text(::load)
    fun b() = text(::foo)
    fun c() = text(::opt)
    fun d() = text(::gen)
    fun e() = text(::num)
    fun f() = text(::two)
}
fun main() { val c = C(); println(c.a()); println(c.b()); println(c.c()); println(c.d()); println(c.e()); println(c.f()) }
// CASE: inherited from Java and imported
// FILE: J.java
public class J { public static String of() { return "static of J"; } public static String st = "field of J"; public String getGetter() { return "getter of J"; } }
// FILE: Main.kt
import m.one
import m.O.three
import m.*
fun text(f: () -> String) = f()
fun <R> run2(f: () -> R) = f()
val of = "file"
fun st() = "file"
val one = "file"
fun two() = "file"
val three = "file"
fun four() = "file"
fun getter() = "file"
class K : J() { fun a() = text(::of) + ", " + run2(::of) + ", " + text(::st) + ", " + run2(::st)
  inner class I { fun a() = text(::of) }
}
class L { val of = "L"; inner class K2 : J() { fun a() = text(::of) + ", " + run2(::of) } }
fun main() { println(K().a()); println(K().I().a()); println(L().K2().a()); println(text(::one)); println(run2(::one)); println(text(::two)); println(run2(::two)); println(text(::three)); println(run2(::three)); println(text(::four)) }
// FILE: m/A.kt
package m
fun one() = "imported"
val two = "star imported"
object O { fun three() = "imported from object" }
// CASE: in outer code where the inner one doesn't fit
fun text(f: () -> String) = f()
class E {
    val v = "property"
    fun a(): String {
        fun v() = "outer local"
        return run {
            fun v(x: Int) = "inner"
            text(::v)
        }
    }
}
fun <T> on(f: () -> T): T = f()
class X
val X.n: Int get() = 5
fun X.k() = 6
class C { fun n() = "member"; val k = "member"; fun a() = with(X()) { on(::n) + on(::k) + 1 } }
fun main() { println(E().a()); println(C().a()) }
// CASE: that leave out default values before outer ones that fit
fun String.up() = "up"
fun Int.up() = "Int"
object Test1 {
    fun <T> foo(f: () -> T): T = f()
    fun bar(): Int = 0
    object Scope {
        fun bar(x: Int = 0): String = "scope"
        fun test(): String { val result = foo(::bar); return result + result.up() }
    }
}
object Test0 {
    fun <T> foo(f: () -> T): T = f()
    fun baq(): Int = 0
    object Scope {
        fun baq(x: Int = 0): String = "scope"
        fun test(): String { val result = foo(::baq); return result + result.up() }
    }
}
fun <T> sus(f: suspend () -> T, t: () -> T): T = t()
object Test2 {
    suspend fun bar(): Int = 0
    object Scope {
        fun bar(): String = ""
        fun test(): String { val result = sus(::bar) { "sus" }; return result + result.up() }
    }
}
class Out {
    fun <T> foo(f: () -> T): T = f()
    fun bar(): Int = 0
    fun baz(x: Int = 1): Int = 0
    inner class In {
        fun bar(x: Int = 0): String = "in"
        fun baz(): String = "in"
        fun test(): String { val a = foo(::bar); val b = foo(::baz); return a + a.up() + b + b.up() }
    }
}
class C1 { fun bar(x: Int = 0): String = "c1" }
fun bar(): Int = 1
fun <T> foo(f: () -> T): T = f()
fun <T> foo1(f: (Int) -> T): T = f(1)
fun C1.t(): String { val a = foo(::bar); return a + a.up() }
fun t2(c: C1): String = with(c) { val a = foo(::bar); a + a.up() }
class X { fun q(x: Int = 0): String = "X"; fun two(x: Int, y: Int = 0): String = "X" }
class Y {
    fun q(): Int = 1
    fun two(x: Int): Int = 1
    fun a() = with(X()) { val a = foo(::q); val b = foo1(::two); a + a.up() + b + b.up() }
    fun X.b(): String { val a = foo(::q); val b = foo1(::two); return a + a.up() + b + b.up() }
    fun local(): String {
        fun q(x: Int = 0): String = "local"
        fun two(x: Int, y: Int = 0): String = "local"
        val a = foo(::q)
        val b = foo1(::two)
        return a + a.up() + b + b.up()
    }
}
class E1 { fun a(): String { val a = foo(::ext); return a + a.up() } }
fun E1.ext(x: Int = 0): String = "ext"
fun ext(): Int = 1
fun main() {
    println(Test1.Scope.test()); println(Test0.Scope.test()); println(Test2.Scope.test()); println(Out().In().test()); println(C1().t()); println(t2(C1()))
    println(Y().a()); with(Y()) { println(X().b()) }; println(Y().local()); println(E1().a())
}
// CASE: beside statics and hidden properties, and with smart casts and type arguments
// FILE: J.java
public class J { public static int st = 5; public static int of() { return 6; } }
// FILE: Main.kt
fun text(f: () -> String) = f()
fun <R> run2(f: () -> R) = f()
fun st() = "file"
fun of() = "file"
class K : J() {
    fun a() = run2(::st) + 1
    fun b(): Int = run2(::of)
    fun c(): Int { val x = run2(::of); return x + 1 }
}
fun values() = "file"
enum class En { A, B; fun a() = run2(::values); fun b(): Array<En> = run2(::values); companion object { fun c() = run2(::values) } }
val hidden = "file"
open class Hiding { private val hidden = "private" }
class Shown : Hiding() { fun hidden() = "member"; fun a() = text(::hidden) + ", " + text(this::hidden) }
class Plain : Hiding() { fun a() = text(::hidden) }
val value = "file"
val counted = "file"
class Box<T>(val v: T) { fun value(): T = v }
class Counting { fun counted(vararg x: Int, y: Int) = "member"; fun a() = text(::counted) }
val cast = "file"
open class Open { fun a() = if (this is Sub) text(::cast) + ", " + run2(::cast) else "" }
class Sub : Open() { fun cast() = "member" }
fun Open.b() = if (this is Sub) text(::cast) else ""
val local = "file"
class Local {
    fun a(): String {
        fun <T> List<T>.local() = "extension of a list"
        return text(::local) + ", " + listOf(1).run { text(::local) }
    }
    fun b(): String {
        fun <T : Local> T.local() = "extension"
        return text(::local)
    }
}
fun main() {
    println(K().a()); println(K().b()); println(K().c())
    println(En.A.a().size); println(En.A.b().size); println(En.c().size)
    println(Shown().a()); println(Plain().a())
    println(with(Box(1)) { text(::value) }); println(with(Box("box")) { text(::value) }); println(Counting().a())
    println(Sub().a()); println(Sub().b())
    println(Local().a()); println(Local().b())
}
