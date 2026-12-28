// CASE: a reference to a member extension in its own body
// NAMES:
// OTHER COLUMNS: Main.kt:4:24
abstract class Foo
object A {
    fun Foo.contains(vararg xs: Int) =
        xs.forEach(this::contains)
}
// CASE: property reference for a KProperty it isn't
// NAMES:
// OTHER COLUMNS: Main.kt:11:16 Main.kt:12:16 Main.kt:13:16 Main.kt:14:20 Main.kt:15:15 Main.kt:16:15 Main.kt:17:30
import kotlin.reflect.*
class B { val one: Int = 1; val three: Int = 3; fun four() = 1; val four: Int = 4 }
val String.one: Int get() = 1
val <T> T.three: Int get() = 1
fun B.four(x: Int) = 1
val top: Int = 1
fun top(): Int = 1
val top2: Int = 1
fun p0(property: KProperty0<Int>) = 1
fun s0(property: KProperty0<String>) = 1
fun t1() = p0(B::one)
fun t2() = p0(B::three)
fun t3() = p0(B::four)
fun t4(b: B) = s0(b::three)
fun t5() = s0(::top)
fun t6() = s0(::top2)
fun t7(): KProperty0<Int> = B::three
// CASE: property reference for a generic KProperty it isn't
// NAMES:
// OTHER COLUMNS: Main.kt:10:21 Main.kt:10:23 Main.kt:11:23 Main.kt:12:21 Main.kt:12:23 Main.kt:5:36 Main.kt:5:52 Main.kt:9:21 Main.kt:9:23
import kotlin.reflect.*
object A
class B { val one: Int = 1; val three: Int = 3 }
val <T> T.three: Int get() = 1
val <K> K.key get() : A = property0(Map.Entry<K, *>::key)
fun <T> property0(property: KProperty0<T>) = A
fun <T> withValue(property: KProperty0<T>, x: T) = A
fun <T> property1(property: KProperty1<String, T>) = A
fun t1() = property0(B::one)
fun t2() = property0(B::three)
fun t3() = withValue(B::one, 1)
fun t4() = property1(B::one)
fun t5() = property1(String::length)
// CASE: reference whose receiver the expected type's isn't
// NAMES:
// OTHER COLUMNS: Main.kt:17:12 Main.kt:19:8 Main.kt:22:13
open class Base { open fun bar(x: CharSequence): Int = 1 }
class KotlinClass
class K1 : Base() { override fun bar(x: CharSequence): Int = 1 }
class K2 : Base() {
    override fun bar(x: CharSequence): Int = 1
    companion object { fun bar(x: String): Int = 1 }
}
class K3 : Base() { companion object { fun baz(x: String): Int = 1 } }
class D
fun foo1(x: (String) -> Int) {}
fun foo2(x: (KotlinClass, CharSequence) -> Int) {}
fun g(f: Int.() -> String) {}
fun h(f: Int.() -> Boolean) {}
fun k(f: Int.(Int) -> Int) {}
fun t() {
    foo2(K1::bar)
    foo2(K2::bar)
    foo1(K3::bar)
    g(D::toString)
    h(Boolean::not)
    k(String::get)
    k(Double::div)
}
// CASE: overloaded reference and untyped lambda as branches
// NAMES:
// OTHER COLUMNS: Main.kt:11:31 Main.kt:12:31 Main.kt:13:35 Main.kt:14:1 Main.kt:18:31 Main.kt:6:1 Main.kt:7:11
class R {
    fun get(i: Int): String = ""
    fun get(s: String): String = ""
    fun one(i: Int): String = ""
}
fun m1(t: Int) = when (t) {
    1 -> R::get
    2 -> { rs, column -> rs.foo(column) }
    else -> error("x")
}
fun m2(t: Int) = if (t == 1) R::get else { rs: R, c -> "" }
fun m3(t: Int) = if (t == 1) R::get else { "" }
fun m4(t: Int) = when (t) { 1 -> R::get; 2 -> { a, b -> 1 }; else -> { x, y -> 2 } }
fun m5(t: Int) = when (t) {
    2 -> { rs, column -> rs.foo(column) }
    else -> error("x")
}
fun m6(t: Int) = if (t == 1) R::get else if (t == 2) { a, b -> "" } else { x, y -> 1 }
// CASE: reference to a function taking a fun interface
// NAMES:
// OTHER COLUMNS: Main.kt:10:11 Main.kt:12:54 Main.kt:6:51 Main.kt:7:52 Main.kt:8:51 Main.kt:9:10
fun interface KSam { fun apply(s: String): String }
class Inv<T>
class K { fun <R> kmap(f: KSam): Inv<R> = TODO(); fun kmapS(f: KSam): Inv<String> = TODO() }
fun take(f: ((String) -> String) -> Inv<String>) {}
fun test(k: K) {
    val m: ((String) -> String) -> Inv<String> = k::kmap
    val m2: ((String) -> String) -> Inv<String> = k::kmapS
    var v: ((String) -> String) -> Inv<String> = k::kmapS
    v = k::kmap
    take(k::kmap)
}
fun r1(k: K): ((String) -> String) -> Inv<String> = k::kmap
// CASE: block member references with type arguments
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
// OTHER COLUMNS: Main.kt:15:6 Main.kt:16:9 Main.kt:17:7 Main.kt:18:7 Main.kt:19:8 Main.kt:20:11 Main.kt:21:16 Main.kt:21:7 Main.kt:7:14 Main.kt:8:21
class G<A> {
    companion { fun foo() { } }
    inner class Inner {
        companion { fun bar() { } }
    }
    fun test() {
        Inner::bar
        G<Int>.Inner::bar
    }
}
class NG
companion fun NG.ext() { }
typealias TAtoNG = NG?
fun test() {
    G::foo
    G<*>::foo
    G?::foo
    NG::ext
    NG?::ext
    TAtoNG::ext
    G<Int, Int>::foo
}
// CASE: projected reference invoke
// NAMES:
class Foo<T : Number>(var x: T) { fun set(y: T) {} }
fun <T : Number> Foo<T>.setX(y: T): T = y
fun <K> id(x: K) = x
fun test(foo: Foo<Float>, f: (Foo<Float>, Int) -> Unit) {
    val r = Foo<*>::setX
    r.invoke(foo, 1)
    id(Foo<*>::set).invoke(foo, 1)
    f.invoke(foo, "")
}
// CASE: callable references of functions that don't fit
// NAMES:
// OTHER COLUMNS: Main.kt:10:11 Main.kt:11:11 Main.kt:12:24 Main.kt:13:9 Main.kt:14:31 Main.kt:15:23
fun callable(): String = ""
fun skip() {}
fun takeS(s: String) {}
fun takeF(f: () -> Int) {}
fun <T> runLike(block: () -> T): T = block()
var v: () -> Int = { 1 }
fun f1(): String = ::callable
annotation class RefIntArray(val e: IntArray = [::skip])
fun test() {
    takeS(::callable)
    takeF(::callable)
    val b: () -> Int = ::callable
    v = ::callable
    val e: String = runLike { ::callable }
    runLike<String> { ::callable }
}
// CASE: callable references of several functions none of which fits
// NAMES:
// OTHER COLUMNS: Main.kt:10:27 Main.kt:11:9 Main.kt:7:11 Main.kt:8:12 Main.kt:9:21
fun over(): String = ""
fun over(x: Int): String = ""
fun takeS(s: String) {}
fun takeF1(f: (String) -> String) {}
var v: () -> Int = { 1 }
fun test() {
    takeS(::over)
    takeF1(::over)
    val z: String = ::over
    val d: (Int) -> Int = ::over
    v = ::over
}
// CASE: callable reference that takes no expected parameters
// NAMES:
// OTHER COLUMNS: Main.kt:6:9
fun foo(b: (Any, Any) -> Unit) {}
fun of(vararg args: Any) {}
fun ofString(vararg args: String) {}
fun main() {
    foo(::of)
    foo(::ofString)
}
// CASE: references invoked with a receiver in parentheses
// NAMES:
// ONLY JETBRAINS: Main.kt:11:5: TOO_MANY_ARGUMENTS
// ONLY JETBRAINS: Main.kt:11:7: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:8:7: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:9:7: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:11:14 Main.kt:8:10 Main.kt:9:17
fun <T> T.b(): Int = 10
fun top(x: Int): Int = x
fun test() {
    val c = Int::b
    5.(c)().inv()
    5.(Int::b)().inv()
    val t = ::top
    5.(t)()
    5.(Int::inv)()
    val bound = 5::b
    5.(bound)()
}
// CASE: callable reference on a type parameter or a nullable value
// NAMES:
// OTHER COLUMNS: Main.kt:3:14
fun <T> f(s: String?) {
    val r = T::toString
    val b = s::length
}
// CASE: callable reference on an object named with type arguments
// NAMES:
// OTHER COLUMNS: Main.kt:10:16 Main.kt:11:11 Main.kt:11:15 Main.kt:12:12 Main.kt:12:17 Main.kt:7:14 Main.kt:8:16 Main.kt:9:18
object MyUnit
fun <T> T.foo() { }
fun MyUnit.myUnitFoo() { }
object Out { object In { fun foo() {} } }
typealias OutIn = Out.In
fun test() {
    Unit<Int>::foo
    MyUnit<Int>::myUnitFoo
    (MyUnit<Int>)::myUnitFoo
    Out.In<Any>::foo
    OutIn<Any>::foo
    MyUnit<Int>?::foo
}
// CASE: callable reference on an object named by a nullable type
// NAMES:
// OTHER COLUMNS: Main.kt:3:18
object Obj { fun f1() = Unit }
typealias GTObj<K> = Obj
val p = GTObj<*>?::f1
// CASE: misplaced type arguments on a callable reference's left side, left out
// NAMES:
// OTHER COLUMNS: Main.kt:10:47 Main.kt:11:42 Main.kt:12:31 Main.kt:13:36 Main.kt:14:11 Main.kt:14:31 Main.kt:15:31
class Z<T> { fun foo() {} }
class Outer<T> {
    class Middle<B, A> { inner class Inner<C> { fun foo() {} } }
    inner class In<U> {
        typealias Base = String
        typealias WithParam<L> = Z<L>
    }
}
fun f() {
    Outer<Any>.Middle<String, Int>.Inner<Char>::foo
    Outer.Middle<String, Int>.Inner<Char>::foo
    Outer<Int>.In<String>.Base::length
    Outer<Int>.In.WithParam<String>::foo
    Outer.In<String>.WithParam::foo
    Outer.In.WithParam<String>::foo
}
// CASE: a less visible class on the left of a reference in an inline function
// NAMES:
// OTHER COLUMNS: Main.kt:14:11 Main.kt:6:7 Main.kt:7:7
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
private class PC {
    fun f() {}
    val p = 1
}
inline fun test() {
    PC::f
    PC::p
}
class C {
    protected class PC {
        fun f() {}
    }
    inline fun test() {
        PC::f
    }
}
// CASE: references to a class's extensions of other receivers
// NAMES:
// OTHER COLUMNS: Main.kt:18:20 Main.kt:19:22 Main.kt:20:13 Main.kt:20:17 Main.kt:21:22 Main.kt:22:22 Main.kt:23:13 Main.kt:23:17 Main.kt:27:8
import kotlin.reflect.*
fun <K> bar8(f: KProperty2<K, Int, String>) {}
fun <K> bar9(f: KMutableProperty2<K, Int, String>) {}
interface Foo {
    val Int.x1 get() = ""
    val String.x1 get() = ""
    var Int.x2
        get() = ""
        set(value) {}
    var String.x2
        get() = ""
        set(value) {}
    val Int.x3 get() = ""
    var String.x3
        get() = ""
        set(value) {}
    fun <T: Foo> test() {
        bar8<T>(Foo::x1)
        bar8<Foo>(Foo::x2)
        bar8(Foo::x2)
        bar8<Foo>(Foo::x3)
        bar9<Foo>(Foo::x3)
        bar9(Foo::x3)
    }
}
fun outside() {
    Foo::x2
}
// CASE: properties on the left of :: with type arguments or a ?
// NAMES:
// OTHER COLUMNS: Main.kt:11:30 Main.kt:9:42
class a<T> { fun foo() {} }
class b<T1, T2> { fun foo() {} }
fun Int.foo() {}
class Test {
    val <T> List<T>.a: Int get() = size
    val <T> List<T>.b: Int? get() = size
    fun <T> List<T>.t1(): () -> Unit = a::foo
    fun <T> List<T>.t2(): () -> Unit = a<T>::foo
    fun <T> List<T>.t3(): () -> Unit = b?::foo
    fun <T> List<T>.t4() = a<T>::class
    fun <T> List<T>.t5() = b?::class
    fun <T> List<T>.t6() = unresolved?::foo
}
// CASE: a generic reference for overloads of fun interfaces
// NAMES:
fun interface ISam { fun foo(): Int }
fun interface SSam { fun foo(): String }
fun <T : Number> materializeNumber(): T = null!!
fun ab(s: ISam) = 1
fun ab(s: SSam) = ""
fun t() {
    val x: Int = ab(::materializeNumber)
    val y: String = ab(::materializeNumber)
}
// CASE: an overloaded reference each candidate takes
// NAMES:
fun <T> foo(x: (Int, T) -> Int) = 1
fun foo(x: (String) -> Int) = ""
fun bar(x: Int, y: Int) = 1
fun bar(x: String) = 1
fun t() {
    val y: String = foo(::bar)
}
// CASE: references after an operator of an unresolved receiver
// NAMES:
// OTHER COLUMNS: Main.kt:1:22 Main.kt:2:22 Main.kt:3:25
val q = undefinedX > ::unwrap
val r = undefinedX + ::unwrap
val s = undefinedX cabc ::unwrap
// CASE: static LHS arity at
// NAMES:
// OTHER COLUMNS: Main.kt:5:6 Main.kt:6:10 Main.kt:7:11
package a.b
class G<A> { class Nested }
typealias GtoNG<C> = G<Int>
fun test() {
    G::Nested
    a.b.G::Nested
    GtoNG?::Nested
}
// CASE: one inapplicable callable reference
// NAMES:
// OTHER COLUMNS: Main.kt:11:16 Main.kt:3:27 Main.kt:7:9
class One
fun two(x: Int) = Unit
val t1: (String) -> One = ::One
fun r1(): (String) -> Unit { return ::two }
fun a() {
    var f: (String) -> Unit = {}
    f = ::two
    f("")
}
fun take(f: (String) -> Unit) {}
fun b() { take(::two) }
// CASE: reference to an interface's constructor
// NAMES:
// OTHER COLUMNS: Main.kt:3:13
interface A
fun main() {
    val a = ::A
}
// CASE: reference to a parameter in its default value
// NAMES:
// OTHER COLUMNS: Main.kt:3:31
fun test1(test2: () -> Unit = ::test2) {}
private fun test2() {}
fun test3(test4: () -> Unit = ::test4) {}
// CASE: builtin overloaded operator reference
// NAMES:
// OTHER COLUMNS: Main.kt:2:23 Main.kt:3:10
fun consume(x: Any?) {}
fun a() = consume((Int::plus))
val b = 1::plus
val h: (Int, Int) -> Int = Int::plus
// CASE: reference to an enum entry
// NAMES:
// OTHER COLUMNS: Main.kt:2:11
enum class My { V }
val r = My::V
// CASE: reference for a parameter of a type it isn't
// NAMES:
// OTHER COLUMNS: Main.kt:7:12 Main.kt:9:14
abstract class SubFunction : kotlin.Function0<Unit>
fun takeIt(f: SubFunction) {}
fun <T> takeG(x: T, f: SubFunction) {}
fun <T> takeF(x: T, f: () -> String) {}
fun cr() {}
fun test() {
    takeIt(::cr)
    takeG(1, ::cr)
    takeF(1, ::cr)
}
// CASE: reference argument to a declaration being inferred
// NAMES:
// ONLY JETBRAINS: Main.kt:1:11: TYPECHECKER_HAS_RUN_INTO_RECURSIVE_PROBLEM
// OTHER COLUMNS: Main.kt:2:30 Main.kt:3:22
fun g() = run { ::g }
fun h(x: Int) = listOf(1).map(::h)
val a = listOf(1).map(::b)
fun b(x: Int) = a.size + x
// CASE: reference ruled out by the call's receiver
// NAMES:
// OTHER COLUMNS: Main.kt:8:10 Main.kt:8:8 Main.kt:9:10 Main.kt:9:8
import kotlin.reflect.KProperty1
interface A { val bla: CharSequence get() = "" }
class B<T>(val x: T)
fun <K, V> B<K>.foo(p: KProperty1<K, V>) {}
fun <K, V> B<K>.baz(p: KProperty1<out K, V>) {}
class C : A
fun <R : A> B<R>.test() {
    foo(C::bla)
    baz(A::bla)
}
// CASE: property reference that doesn't fit a generic KProperty parameter
// NAMES:
// OTHER COLUMNS: Main.kt:11:10 Main.kt:11:17 Main.kt:12:10 Main.kt:12:14 Main.kt:13:10 Main.kt:13:11 Main.kt:14:10 Main.kt:14:17 Main.kt:9:10 Main.kt:9:11
import kotlin.reflect.*
val Int.x1 get() = ""
val top = 1
fun <K> bar10(f: KProperty1<K, String>) {}
fun <K> bar12(f: KProperty0<K>) {}
fun <K> bar13(f: KMutableProperty0<K>) {}
fun <K> bar14(f: KProperty1<K, K>) {}
fun Int.ext() {
    bar10(::x1)
    bar10(Int::x1)
    bar10(String::length)
    bar12(Int::x1)
    bar13(::top)
    bar14(String::length)
}
// CASE: rich error without the feature
// NAMES: -Xallow-kotlin-package
package kotlin
abstract class RichError
fun f(e: RichError) {}
fun <T : RichError> g() {}
fun h() = RichError::class
// CASE: reference of a narrower receiver
// NAMES:
// OTHER COLUMNS: Main.kt:11:10
interface A
interface B : A { fun mem() {} }
fun A.foo() {}
fun A.ov() {}
fun A.ov(i: Int) {}
fun one(f: (A) -> Unit) {}
fun take(f: (A) -> Unit) {}
fun take(f: () -> Unit) {}
fun t() {
    one(B::foo)
    one(B::ov)
    one(B::mem)
    take(B::foo)
    val v: (A) -> Unit = B::foo
}
// CASE: reference that fits no candidate
// NAMES:
// OTHER COLUMNS: Main.kt:11:7 Main.kt:12:7 Main.kt:13:7 Main.kt:14:10 Main.kt:15:6 Main.kt:15:7
fun two(a: Int, b: Int) {}
fun n(f: () -> Unit) {}
fun n(f: (Int) -> Unit) {}
fun p(f: () -> Unit) {}
fun p(i: Int) {}
fun m(a: Int, f: () -> Unit) {}
fun m(a: String, f: () -> Unit) {}
fun o(a: Int) {}
fun o(a: String) {}
fun t() {
    n(::two)
    n(::bad)
    p(::bad)
    m(1, ::bad)
    o(::bad)
}
// CASE: reference of a projected-out member
// NAMES:
// OTHER COLUMNS: Main.kt:4:81 Main.kt:5:31
class Box<T>(var t: T) { fun put(x: T) {} }
fun take(f: (Box<out CharSequence>, CharSequence) -> Unit) {}
fun t() {
    val r: (Box<out CharSequence>, CharSequence) -> Unit = Box<out CharSequence>::put
    take(Box<out CharSequence>::put)
}
// CASE: receiver passed to a property's reference
// NAMES:
// ONLY JETBRAINS: Main.kt:3:7: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:3:15
val <T> T.x get(): Int = 10
fun rain() {
    5.(Int::x)()
}
// CASE: object reference through a generic call
// NAMES:
// OTHER COLUMNS: Main.kt:6:10
object O { fun compute() {} }
typealias TO = O
fun <I> id(x: I): I = x
fun baz(x: (O) -> Unit) {}
fun main() {
    baz(O::compute)
    baz(id(O::compute))
    baz(id(TO::compute))
}
// CASE: suspend reference for a function type that isn't suspend
// NAMES:
// OTHER COLUMNS: Main.kt:6:10 Main.kt:7:27 Main.kt:9:20
inline fun go1(f: () -> String) = f()
fun builder(c: suspend () -> Unit) {}
suspend fun String.id(): String = this
suspend fun top(): String = ""
fun plain(x: String) {
    go1(x::id)
    val g: () -> String = ::top
    val h = ::top
    builder { go1(x::id) }
}
// CASE: reference to a primitive type's name
// NAMES:
// OTHER COLUMNS: Main.kt:1:14
val f: Int = ::Char
const val c = ::Char.invoke(42)
val g = ::Int
// CASE: generic function referenced on the wrong receiver
// NAMES:
class Outer<A> {
    inner class Inner<C> {
        fun <T> id(x: T): T = x
    }
}
fun test() {
    val d: Outer<Int>.Inner<Int>.(String) -> String = Outer<Int>.Inner<String>::id
}
// CASE: generic function referenced on an inner class of a wrong outer
// NAMES:
class Outer<A> {
    inner class Inner<C> {
        fun <T> id(x: T): T = x
    }
}
fun test() {
    val d: Outer<Int>.Inner<Int>.(String) -> String = Outer<Int, Int>.Inner<String>::id
}
// CASE: reference of uninferred type arguments as an only-input argument
// NAMES:
// OTHER COLUMNS: Main.kt:4:13 Main.kt:5:35 Main.kt:5:36
class Foo7<T>
fun foo7() = null as Foo7<Int>
fun f() {
    val a = ::Foo7 in setOf(foo7())
    val b = setOf(foo7()).contains(::Foo7)
}
// CASE: nested groups
// NAMES:
// OTHER COLUMNS: Main.kt:10:6 Main.kt:11:21 Main.kt:12:6 Main.kt:6:7 Main.kt:7:7 Main.kt:8:7 Main.kt:9:11
package p1.p2.p3
class Outer {
    object Nested
}
fun test() {
    ((p1).p2.p3).Outer.Nested         // PARENTHESIZED_PACKAGE_QUALIFIER_ERROR
    ((p1.p2.p3).Outer).Nested         // PARENTHESIZED_PACKAGE_QUALIFIER_ERROR
    ((p1).p2.p3.Outer).Nested         // PARENTHESIZED_PACKAGE_QUALIFIER_ERROR
    (lbl@(p1).p2.p3.Outer).Nested     // PARENTHESIZED_PACKAGE_QUALIFIER_ERROR
    (p1.p2.p3.Outer).Nested
    (p1.p2.p3.Outer)::toString
    (p1.p2.p3.Outer)::class
}
// CASE: projections without call
// NAMES:
// ONLY JETBRAINS: Main.kt:3:16: EXPLICIT_TYPE_ARGUMENTS_IN_PROPERTY_ACCESS
// ONLY JETBRAINS: Main.kt:3:16: WRONG_NUMBER_OF_TYPE_ARGUMENTS
// ONLY JETBRAINS: Main.kt:3:27: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:3:9: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:9: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:9: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:9: FUNCTION_CALL_EXPECTED
// ONLY JETBRAINS: Main.kt:3:9: NO_VALUE_FOR_PARAMETER
val a = listOf(1).size<*>
fun b() = foo().Wrapper<*>::class
val c = sdf()()<out Any>::unwrap
val d = sdf<out Any>::unwrap
// CASE: expected type
// NAMES:
// OTHER COLUMNS: Main.kt:11:28
interface X
interface Y
object Z : X, Y
fun X.d(): Int = 0
fun Y.d(): Long = 0
fun h(x: List<() -> Int>) { }
fun test() {
    val f: () -> Int = Z::d
    val g: List<() -> Long> = listOf(Z::d)
    h(listOf(Z::d))
    val s: () -> String = Z::d
}
// CASE: references to contextual declarations
// NAMES: -XXLanguage:+CallableReferencesToContextual
// OTHER COLUMNS: Main.kt:18:14
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class Logger
class Other
context(logger: Logger) fun info(s: String) { }
context(a: Logger) val p: Int get() = 1
context(b: Other) val p: Int get() = 2
context(a: Logger) val q: () -> Int get() = { 1 }
val q: context(Logger) () -> Int get() = { 2 }
fun <T> accept(t: T) { }
fun noLogger() {
    ::info
    ::p
}
context(logger: Logger)
fun withLogger() {
    val r: (String) -> Unit = ::info
    accept<context(Logger) (String) -> Unit>(::info)
    val s = ::p
    val qs = ::q
    val q1: () -> (() -> Int) = ::q
    val q2: () -> (context(Logger) () -> Int) = ::q
}
// CASE: a named reference that names nothing
// NAMES:
// OTHER COLUMNS: Main.kt:10:18 Main.kt:11:20 Main.kt:12:11 Main.kt:7:18 Main.kt:8:21 Main.kt:9:21
fun th(vararg args: Int, func: () -> Unit) {}
fun th(args: String, func: () -> Unit) {}
fun fo(args: Int, func: () -> Unit) {}
fun fo(args: String, func: () -> Unit) {}
fun g(args: Int, func: () -> Unit) {}
fun test() {
    th(1, func = ::nope)
    th(true, func = ::nope)
    th(1, 2, func = ::nope)
    fo(1, func = ::nope)
    g(true, func = ::nope)
    fo(1, ::nope)
}
// CASE: callable reference whose member's result misses the expected type
// NAMES:
// OTHER COLUMNS: Main.kt:9:1
fun expectString(f: () -> String) {}
fun foo(): String = ""
class A {
    fun foo(): Int = 0
    fun test() { expectString(::foo) }
}
fun A.bar(): String = ""
class B { fun bar(): Int = 0 }
fun B.bar(): String = ""
val r: (B) -> String = B::bar
val s: (B) -> Int = B::bar
// CASE: references of String's constructor and the written receiver's extension
// NAMES:
// OTHER COLUMNS: Main.kt:8:28
interface IA
interface IB : IA
fun IA.extFun(x: IB) {}
fun IB.extFun(x: IA) {}
val sRef = ::String
val s: String = sRef()
val e: IB.(IB) -> Unit = IA::extFun
val f: IB.(IB) -> Unit = IB::extFun
// CASE: callable reference assigned
// NAMES:
fun baz(options: String = ""): String = ""
fun bar(normalizeNames: Boolean = false): String = ""
fun bar2(): String = ""
val cs: CharSequence = ""
fun expectString(x: String) {}
fun foo(c: Boolean) {
    var d1: () -> CharSequence = { cs }
    d1 = ::bar2
    expectString(d1.invoke())
    var d2: () -> CharSequence = { cs }
    d2 = ::baz
    expectString(d2.invoke())
    var d4: () -> CharSequence = { cs }
    d4 = if (c) ::baz else ::bar
    expectString(d4.invoke())
}
// CASE: reference to a context overload
// NAMES:
fun baz() {}
context(s: String)
fun baz() {}
fun test() {
    ::baz
    val f: () -> Unit = ::baz
}
// CASE: suspend property reference
// NAMES:
// OTHER COLUMNS: Main.kt:2:9 Main.kt:4:13
import kotlin.coroutines.coroutineContext
val c = ::coroutineContext
suspend fun s() {
    val e = ::coroutineContext
    val f = coroutineContext
}
fun g() { val h = coroutineContext }
// CASE: references to synthetic Java properties
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
import kotlin.reflect.KProperty1
class MyThread : Thread() {
    fun refs() = listOf(::name, this::name)
}
class MyEx : RuntimeException() {
    val m = ::message
}
val r = Thread::getName
val s = Thread::name
val t = Thread::isDaemon
val u = java.util.ArrayList<String>::size
val v = Thread()::name
val w: Thread.() -> String = Thread::name
val x: KProperty1<Thread, String> = Thread::name
val y = RuntimeException::message
val z = Exception()::cause
val e1 = Thread.State.NEW::name
val e2 = java.util.concurrent.TimeUnit::ordinal
val s1 = StringBuilder::length
val c1 = java.util.Calendar::time
val dl by Thread()::name
fun g() {
    val d by Thread()::name
    listOf(Thread()).map(Thread::name)
    listOf(Thread()).map { it.name }
}
// CASE: failed system fixation
// NAMES:
// ONLY OURS: Main.kt:3:5: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:4:51: CANNOT_INFER_PARAMETER_TYPE
// OTHER COLUMNS: Main.kt:1:43 Main.kt:3:14 Main.kt:9:35
fun <R> g(r: R, k: Int) { for (t in r - 1 .. k) {} }
fun f(k: Int) {
    sequence {
        val references = MutableList234(k) { it }.apply {
            this[1] = k + 1
            val q = this[1]
        }
        fun mark(): Int {
            val index = references[1]
            references[1] = 2
            return 0
        }
        yield(1)
    }
}
