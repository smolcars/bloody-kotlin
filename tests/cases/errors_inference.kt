// CASE: an alias argument inside the class's
// NAMES:
// ONLY JETBRAINS: Main.kt:5:16: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:6:16: ARGUMENT_TYPE_MISMATCH
// OTHER COLUMNS: Main.kt:5:15 Main.kt:6:15
class Cons<T>(val head: T, val tail: Cons<T>?)
typealias C<T> = Cons<T>
typealias CC<T> = C<C<T>>
typealias CD<T> = Cons<Cons<T>>
val test3 = CC(1, 2)
val test4 = CD(1, null)
val test5 = CC(C(1, null), null)
// CASE: one argument's conflicting captures
// NAMES:
typealias TMap<T> = Map<T, T>
fun <T> foo2(m: TMap<T>) = m
fun <T> cp(a: MutableList<T>, b: MutableList<T>) {}
fun bar2(m: TMap<*>, x: MutableList<out Number>) {
    foo2(m)
    cp(x, x)
}
// CASE: an error type left of an intersection
// NAMES:
// OTHER COLUMNS: Main.kt:4:12 Main.kt:4:14
fun <T> f() {
    val w: List & Any = null!!
    val u: Unr & Any = null!!
    val y: T<Int> & Any = null!!
}
// CASE: a nested object with its outer class's type arguments
// NAMES:
// OTHER COLUMNS: Main.kt:6:22 Main.kt:7:18
class Outer<T> {
    object Nested { fun f() = 1 }
    class NC { fun g() = 1 }
}
fun main() {
    Outer<Int>.Nested::toString
    Outer<Int>.NC::g
}
// CASE: a type alias parameter's bound
// NAMES:
// OTHER COLUMNS: Main.kt:1:13
typealias R<T: List<R>> = List<T>
// CASE: builder uninferred in bound
// NAMES:
// ONLY OURS: Main.kt:3:12: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:4:12: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:3:22 Main.kt:3:38 Main.kt:4:22 Main.kt:4:36 Main.kt:5:14 Main.kt:5:28
fun <T> T.extension() {}
fun <R> c(lambda: (List<R>) -> Unit) {}
fun t1() { buildList { val x = listOf(this) } }
fun t2() { buildList { val p = Pair(this, 1) } }
fun t3() { c { it.extension() } }
fun t4() { buildList { add(1); val x = listOf(this) } }
// CASE: null for an uninferred non-null variable
// NAMES:
// OTHER COLUMNS: Main.kt:4:8 Main.kt:5:9 Main.kt:6:9 Main.kt:7:8
fun <T> foo(a: T & Any) {}
fun <T : Any> foo7(a: T) {}
fun t(s: String?) {
    foo(null)
    foo7(null)
    foo7(s)
    foo(s)
}
// CASE: explicit type arguments out of their bounds
// NAMES:
// OTHER COLUMNS: Main.kt:11:16
fun <T, U : Comparable<U>> cmp(f: (T) -> U): Int = 1
fun <T, U : Comparable<U>> cmpv(f: U): Int = 1
fun <U : Number> c6(f: () -> U): Int = 1
fun <U : Number> c7(x: Int, f: () -> Int): Int = 1
fun s(): String = ""
fun t() {
    cmp<String?, Boolean?> { it != "" }
    cmpv<String?, Boolean?>(true)
    c6<String>(fun() = "")
    c7<String>(1, { 1 })
    c6<String>(::s)
}
// CASE: signed and unsigned literals for one variable
// NAMES:
// OTHER COLUMNS: Main.kt:12:19 Main.kt:4:19 Main.kt:5:19 Main.kt:9:19
fun <K> select(x: K, y: K): K = TODO()
fun takeAny(a: Any) {}
fun t() {
    val a = select(1, 1u)
    val b = select(1u, 1)
    val c = select(1L, 1u)
    val d = select(1, 1uL)
    takeAny(select(1, 1u))
    val h = listOf(1, 1u)
    val i = listOf("abc", 1, 5u)
    val j = listOf(1.5, 1, 5u)
    val k = listOf(1, 5u, null)
}
// CASE: nested calls and a second type parameter
// NAMES:
// ONLY JETBRAINS: Main.kt:6:25: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:4:11 Main.kt:4:7 Main.kt:5:9 Main.kt:6:7
fun <T> id(t: T): T = t
fun <A, B> pair(a: A, b: B): A = a
fun test() {
    id(id { undefined() })
    pair({ undefined() }, 1)
    id({ undefined() }).toString()
}
// CASE: what infers the type parameter
// NAMES:
// OTHER COLUMNS: Main.kt:8:10
fun <T> id(t: T): T = t
fun <T> run2(f: () -> T): T = f()
fun test() {
    val x: String = id { undefined() }
    val f = { undefined() }
    id(f)
    id { undefined(); 1 }
    run2 { undefined() }
    run2<String> { undefined() }
}
// CASE: CL declared bound
// NAMES: -XXLanguage:+CollectionLiterals
open class MyList<T> {
    companion object {
        operator fun <T> of(vararg t: T): MyList<T> = MyList()
    }
}
interface X
interface MyListOutA<out A> {
    companion object {
        operator fun <A> of(vararg t: A): MyListOutA<A> = object : MyListOutA<A> { }
    }
}
fun <Z : MyList<String>> fullyRestrictedId(z: Z): Z = z
fun <T: MyListOutA<X>> idOutA(t: T): T = t
fun test(x: X) {
    fullyRestrictedId([null])
    fullyRestrictedId([42])
    fullyRestrictedId(["a", null])
    idOutA([42])
    idOutA([42, null])
    val a: MyList<String> = fullyRestrictedId([null])
    fullyRestrictedId([])
    fullyRestrictedId(["a"])
    idOutA([x])
}
// CASE: a call alone
// NAMES: -XXLanguage:+EagerLambdaAnalysis
// ONLY OURS: Main.kt:2:21: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:2:29 Main.kt:2:37
fun test() {
    listOf(1, 2, 3).flatMap { listOf() }
}
// CASE: declaration check names
// NAMES:
// OTHER COLUMNS: Main.kt:11:28
import kotlin.contracts.*
abstract class A {
    abstract val e3: Int = 0; get() = 1
    abstract var c3: Int = 0; set(v) {}
}
class B<T, F, E, K> where T : F?, F : E, E : F, E : K, K : E
@OptIn(ExperimentalContracts::class)
object O { val kind = InvocationKind.EXACTLY_ONCE }
@OptIn(ExperimentalContracts::class)
inline fun f(block: () -> Unit) {
    contract { callsInPlace(block, O.kind) }
    block()
}
fun g() {
    for (j in collection) {}
    for (j in unknown(1)) {}
}
// CASE: dynamic subjects and inferred type arguments
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun subject(): dynamic = null
fun <T> parse(s: String): T = TODO()
fun f(b: Boolean, s: String): dynamic {
    val a = when (subject()) { is Any -> "" }
    val n = when (subject()) { is Any? -> "" }
    val m = when (subject()) { is Any -> ""; null -> "" }
    return if (b) throw IllegalStateException() else parse(s)
}
fun g(s: String): String = parse(s)
// CASE: generic call whose argument's constraint doesn't hold
// NAMES:
// OTHER COLUMNS: Main.kt:11:8 Main.kt:8:8
interface A<T>
class Inv<T>
fun <T: Any> doA(i: A<T?>) {}
fun <T: Any> g(i: A<T?>, b: T) {}
fun <T> foo(array: Array<Array<T>>): Array<Array<T>> = array
fun <T> n(a: Inv<Inv<T>>): T = null!!
fun test(inv: A<Int>, array: Array<Array<out Int>>, i3: Inv<Inv<out Int>>) {
    doA(inv)
    g(inv, 1)
    g(inv, "")
    foo(array)
    val f: Array<out Array<out Int>> = foo(array)
    val s: String = n(i3)
}
// CASE: type parameter as an expression
// NAMES:
fun use(a: Any) {}
fun <T> f() {
    use(T)
    T()
    T = ""
    T.create()
}
// CASE: upper bound violated in a typealias expansion
// NAMES:
class Num<T : Number>
typealias N<T> = Num<T>
val a: N<String>? = null
val b: Num<String>? = null
// CASE: wrong number of type arguments
// NAMES:
// OTHER COLUMNS: Main.kt:4:15 Main.kt:5:32 Main.kt:6:32 Main.kt:6:39
fun myFun(i: String) {}
fun myFun(i: Int) {}
fun test() {
    myFun<Int>(3)
    val m1 = java.util.HashMap<String, String, String>()
    val m2 = java.util.HashMap<String>()
}
// CASE: a nullable argument for an uninferred T & Any
// NAMES:
// OTHER COLUMNS: Main.kt:5:8 Main.kt:6:8 Main.kt:8:8
class Foo<T, U>
fun <W> foo(x: W & Any) {}
fun <T, U> bar(x: Foo<T & Any, U>) {}
fun <R, T : Any> use(x: String?, r: R, t: T, f: Foo<R, R>) {
    foo(x)
    foo(r)
    foo(t)
    bar(f)
}
// CASE: the least bad of several inapplicable candidates
// NAMES:
// OTHER COLUMNS: Main.kt:11:8
fun foo(x: String) {}
fun foo(x: Int) {}
fun <T : Number> gen(x: T) {}
fun <T : CharSequence> gen(x: List<T>) {}
fun bar(a: Any) {}
fun bar(a: Int) {}
fun baz() {}
fun baz(s: Int) {}
fun test(n: Int?) {
    foo(n)
    gen(n)
    bar(1, 2)
    bar()
    baz(1, 2)
}
// CASE: KClass of a type parameter that may be null in a signature
// NAMES:
fun <T> f1() = T::class
fun <T : Any> f2() = T::class
fun <A, B> pairOf(a: A, b: B): Map<A, B> = null!!
fun <T, K> f3() = pairOf(T::class, K::class)
fun <T> f4() = pairOf(T::class, 1)
fun <T> f5(): Any = T::class
class Foo<T> {
    fun f() = T::class
}
fun <T, K> mapOf(e: T, b: K): Map<T, K> = null!!
fun <T, K> f6() = mapOf(T::class, K::class)
fun minOf(a: Long, b: Int): Long = a
fun f7(): Long = minOf(1L, 2L)
// CASE: nested typealias that captures outer type parameters
// NAMES:
class Generic<T> { inner class Inner }
open class Owner<TO> {
    inner class Inner
    inner class InnerGeneric<TI>
    typealias WrongInnerTA = Inner
    typealias WrongInnerGenericTA<T> = InnerGeneric<T>
    typealias A1 = Generic<Inner>
    typealias A2 = Generic<WrongInnerTA>
    typealias A3<L> = InnerGeneric<InnerGeneric<L>>
    typealias Ok = Owner<Int>.Inner
    typealias A4 = WrongInnerTA
    fun f(x: WrongInnerTA) {}
}
class Two<A, B> {
    inner class I
    typealias T2 = I
}
// CASE: local typealiases of a type parameter without the feature
// NAMES:
inline fun <reified T> f4(b: Boolean): Any {
    typealias X = T
    typealias Y = T?
    return ""
}
// CASE: generic call in a nested if with a star-projected expected type
// NAMES:
// OTHER COLUMNS: Main.kt:10:39 Main.kt:6:28 Main.kt:8:42 Main.kt:8:53
interface Promise<T>
fun <T> mat(): Promise<T> = TODO()
fun f1(x: Int, p1: Promise<String>, p2: Promise<Int>): Promise<*> =
    if (x == 0) p1 else if (x == 3) mat() else p2
fun f2(x: Int, p1: Promise<String>): Promise<*> =
    if (x == 0) p1 else mat()
fun f3(x: Int, p1: Promise<String>): Promise<*> =
    if (x == 0) p1 else { if (x == 3) mat() else mat() }
fun f4(x: Int, p1: Promise<String>): Promise<*> =
    when { x == 0 -> p1; x == 3 -> mat(); else -> p1 }
fun f5(x: Int, p1: Promise<String>): Promise<*> =
    when { x == 0 -> p1; else -> when { x == 3 -> mat(); else -> p1 } }
// CASE: inner typealias's constructor called on an instance
// NAMES:
// OTHER COLUMNS: Main.kt:12:18
class Pair<X, Y>(val x: X, val y: Y)
class C<T> {
    inner typealias P = Pair<T, T>
    inner typealias P1<X> = Pair<X, T>
}
class Outer {
    inner class Inner
    inner typealias TestInner = Inner
}
val c = C<Int>()
val test0: Pair<Int, Int> = c.P(1, 1)
val test1 = c.P1<String>("", 1)
val test2: Pair<String, Int> = c.P1("", 1)
val test3: Pair<String, String> = C<Int>().P(1, 1)
val test4 = Outer().TestInner()
// CASE: constructor of a typealias with unresolved type arguments
// NAMES:
class Foo<A>
typealias Bad = Foo<Unknown>
typealias Bad2 = Unknown2
fun h() = Bad()
fun h2() = Bad2()
open class Owner<TO> {
    inner class InnerGeneric<TI>
    typealias TA2<T> = Owner<T>.InnerGeneric<TO>
    fun <T> t1() = Owner<T>().TA2<T>()
    fun t2() = TA2()
}
// CASE: a member and extensions that don't take the arguments
// NAMES:
// OTHER COLUMNS: Main.kt:6:15
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun test(mc: MutableCollection<out CharSequence>, l: List<String>) {
    mc.addAll(mc)
    mc.addAll(listOf(""))
    mc.addAll(arrayListOf())
    mc.addAll(emptyList())
    l.contains(1)
}
// CASE: identity equality of a type parameter and a primitive
// NAMES:
// OTHER COLUMNS: Main.kt:4:13 Main.kt:5:13 Main.kt:6:13
interface Buffered
interface AIPowered
fun <P> p1(printer: P, s: String) where P : Buffered, P : AIPowered {
    printer === 20
    printer == 20
    printer !== 'c'
}
// CASE: bounds violated deeper in a typealias's expansion
// NAMES:
interface I
open class TK<T : I, K : I>
typealias One<X> = TK<X, X>
typealias OneList<X> = List<TK<X, X>>
fun foo1(x: One<Any>) {}
fun foo2(x: OneList<Any>) {}
// CASE: implementations of different visibilities inherited together
// NAMES:
abstract class CV { internal val x: Int get() = 10 }
interface IV { val x: Int get() = 10 }
abstract class CC3 : CV(), IV
abstract class CF { internal open fun f() {} }
interface IF { fun f() {} }
abstract class CC5 : CF(), IF
abstract class CH { open fun f() {} }
abstract class CC7 : CH(), IF
abstract class CA { internal abstract val x: Int }
abstract class CA3 : CA(), IV
// CASE: static-like members through a generic left side
// NAMES:
// OTHER COLUMNS: Main.kt:13:6 Main.kt:14:9 Main.kt:15:10 Main.kt:16:10 Main.kt:16:8 Main.kt:17:16 Main.kt:17:7 Main.kt:18:11 Main.kt:19:6 Main.kt:20:9 Main.kt:21:13 Main.kt:22:10 Main.kt:23:7 Main.kt:24:11 Main.kt:25:14 Main.kt:26:7
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class G<A> { class Nested; companion object { fun cf() {} } }
class NG { class Nested; companion object }
enum class E { X }
typealias GtoG<B> = G<B>
typealias GtoNG<C> = NG
typealias NGtoG = G<String>
typealias TAtoNC = NG?
fun NG.Companion.foo() {}
object Obj
fun Obj?.f3() {}
typealias GTObj<K> = Obj
fun test() {
    G::Nested
    GtoG::Nested
    GtoNG::Nested
    NG<*>::Nested
    G<Int, Int>::Nested
    GTObj?::f3
    G::cf
    G<*>::Nested
    GtoNG<*>::Nested
    NGtoG::Nested
    NG::foo
    TAtoNC::foo
    GTObj<*>?::f3
    E?::values
}
// CASE: a function's name as a value
// NAMES:
fun <K, T> foo(x: (K) -> T): Pair<K, T> = TODO()
fun bar(x: Int) = 1
fun baz() = 1
fun test() {
    val y = foo
    val w = bar
    val v = baz
}
// CASE: an infix call of a generic function without parameters
// NAMES:
class C { fun <T> f() {} }
fun u() = C() f 1
// CASE: too many arguments for a generic function
// NAMES:
fun <T> h() {}
val x: String = h(1)
// CASE: Suppress on a type parameter with a bound after where
// NAMES:
// OTHER COLUMNS: Main.kt:2:14 Main.kt:6:18
fun <@Suppress("INITIALIZER_TYPE_MISMATCH") T> f(
    x: Int = ""
) where T : Any {}

class C<@Suppress("INITIALIZER_TYPE_MISMATCH") T>(
    val x: Int = ""
) where T : Any
// CASE: arguments of unresolved calls
// NAMES:
// OTHER COLUMNS: Main.kt:4:25 Main.kt:4:36 Main.kt:6:14
fun <T> consume(it: T) {}
class C
fun f(c: C) {
    undefined({ x -> }, ::consume, ::nonexistent)
    c.nope({ x -> })
    nope.x.y(::consume)
}
// CASE: uninferred nullable variable in an argument
// NAMES:
// OTHER COLUMNS: Main.kt:10:16 Main.kt:9:14
class A<T1, T2>
class V<R> {
    fun foo2(x: A<String?, R & Any>) {}
    fun foo4(x: Array<out R & Any>) {}
}
fun <K> g(): A<String?, K?> = null!!
fun <K> arr(): Array<K?> = null!!
fun <R> f(vp: V<R>) {
    vp.foo2(g())
    vp.foo4(arr())
}
// CASE: bound violated beside an unresolved bound
// NAMES:
open class Foo
class Bar<T : Foo>
class Buzz<T> where T : Bar<Int>, T : Nioho
// CASE: join of Nothing? and Unit
// NAMES:
// OTHER COLUMNS: Main.kt:9:39
fun <T> sel(a: T, b: T): T = a
interface F<out R>
fun test(x: () -> Nothing?, u: F<Nothing?>, v: F<Unit>) {
    val a: Unit? = sel(null, Unit)
    val b: F<Unit?> = sel(u, v)
    val c = sel(x, { })
    val d = sel(null as (() -> Nothing?)?, { })
    arrayOf<() -> Nothing>().indexOf { }
    arrayOf<() -> Nothing?>().indexOf { }
    val e: Int = c
}
// CASE: call fixed to an intersection with a builder's variable
// NAMES:
// OTHER COLUMNS: Main.kt:10:12 Main.kt:12:14 Main.kt:15:12 Main.kt:7:14
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
interface B
fun <T> two(x: T, y: T) {}
fun <T> one(x: T) {}
class Box<U> { fun put(x: U) {}; fun get(): U = null!! }
fun <X> buildBox(block: Box<X>.() -> Unit): X = null!!
fun f() {
    buildBox {
        val x = get()
        x as B
        two(unres, x)
    }
    buildBox {
        val x = get()
        x as B
        one(x)
    }
    val n: Int = buildBox {
        val x = get()
        x as B
        one(x)
        put(1)
    }
}
// CASE: typealias constructor out of a captured bound
// NAMES:
// OTHER COLUMNS: Main.kt:6:20
class Bound<X, Y : X>(val x: X, val y: Y)
typealias BOutIn<T> = Bound<out List<T>, in T>
typealias BOut<T> = Bound<out List<T>, List<T>>
typealias BIn<T> = Bound<in List<T>, List<T>>
fun <T> lst(): List<T> = null!!
val t1 = BOutIn(lst(), null!!)
val t2 = BOut(lst<Int>(), lst<Int>())
val t3 = BIn(lst<Int>(), lst<Int>())
// CASE: member of a property being inferred
// NAMES:
// ONLY OURS: Main.kt:3:16: TYPECHECKER_HAS_RUN_INTO_RECURSIVE_PROBLEM
class T {
    private val a = object {
        init { b }
    }
    val b = a.x
}
// CASE: implicit invoke of a type parameter's value
// NAMES:
inline operator fun <reified T> T.invoke(): T = this
class H { val p: Int = 1 }
inline operator fun <reified T> Int.invoke(x: T) {}
fun <A> main(tp: A, h: H) {
    tp()
    h.p(tp)
}
// CASE: wrong number of type arguments, 2
// NAMES:
// OTHER COLUMNS: Main.kt:6:7 Main.kt:7:7 Main.kt:8:7 Main.kt:9:7
class C<T> { companion object { operator fun <T> invoke(name: String) = C<T>() } }
class D<T>
fun <T> g() {}
fun h() {}
fun main() {
    C<Int, Int, Int>("")
    D<Int, Int>("")
    g<Int, Int>(1)
    h<Int>(1)
}
// CASE: type arguments within no overload's bounds
// NAMES:
fun <T : Number> f(x: T) {}
fun <T : CharSequence> f(x: T) {}
fun <T : Number> g(x: T) {}
fun test() {
    f<Any>(1)
    g<Any>(1)
    f<Int>(1)
}
// CASE: less visible types of inline declarations
// NAMES:
// OTHER COLUMNS: Main.kt:3:28
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
private open class P
private interface I
inline fun g() { object : P() {} }
inline fun h() { class L : I }
inline fun <T : I> k() {}
// CASE: unresolved type argument
// NAMES:
fun <T> foo(s: String) {}
fun <T> bar() {}
fun t() {
    foo<Foo>("")
    bar<Foo>()
}
// CASE: generic inner throwable
// NAMES:
class Test1<T, B> : Exception() {
    inner class Test2<S> : Throwable()
}
// CASE: arguments of a call out of its bounds
// NAMES:
class Out<out X>
class A<T> {
    fun <E : Out<T>> foo1(x: E) = 1
}
fun <E : Number> num(x: List<E>) = 1
fun <T> make(): Out<T> = Out()
fun t(a: A<out CharSequence>) {
    a.foo1<Out<CharSequence>>(Out())
    a.foo1<Out<CharSequence>>(make())
    num<String>(emptyList())
}
// CASE: expected type with a conflicting projection
// NAMES:
// OTHER COLUMNS: Main.kt:2:38
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class InInner<in G>
fun c1(): InInner<out Char> = InInner()
fun c2(): InInner<in Char> = InInner()
// CASE: error type as a type argument for a variable
// NAMES:
// OTHER COLUMNS: Main.kt:11:12 Main.kt:12:7 Main.kt:13:7 Main.kt:14:7
class Foo<T>
class Bar<S>
fun <T> consume(x: Foo<out T>, y: Foo<out T>) {}
fun <T> c0(x: T) {}
fun <T> c1(x: List<T?>) {}
fun <T> c2(x: Foo<Bar<T>>) {}
fun <T> c3(x: Map<String, T>) {}
fun f(x: Foo<out Bar<Int>>) {}
fun test(fe: Foo<ErrorType>, fb: Foo<Bar<Int>>, e: ErrorType, l: List<ErrorType>, m: Map<ErrorType, String>) {
    consume(fb, fe)
    consume(fe, fe)
    c0(e)
    c1(l)
    c2(fe)
    c3(m)
    f(fe)
}
// CASE: star projection within a type argument for a variable
// NAMES:
// OTHER COLUMNS: Main.kt:11:12 Main.kt:12:12 Main.kt:13:12
class Out<out T>
class In<in T>
class Inv<T>
fun <R> choose1(c: Out<Out<R>>) {}
fun <R> choose2(c: In<In<R>>) {}
fun <R> choose3(c: Inv<Inv<R>>) {}
fun <R> choose4(c: Out<Inv<R>>) {}
fun <R> choose5(c: Inv<Inv<R>>, r: R) {}
fun f(o: Out<Out<*>>, i: In<In<*>>, inv: Inv<Inv<*>>, oi: Out<Inv<*>>) {
    choose1(o)
    choose2(i)
    choose3(inv)
    choose4(oi)
    choose5(inv, 1)
}
// CASE: unresolved parameter types
// NAMES:
fun bar(f: (A) -> Unit) {}
fun <K> foo(x: K) {}
fun test() {
    bar { a -> }
    foo<(Unresolved) -> Float> { x -> 1f }
}
// CASE: local inner
// NAMES:
class X<T> {
    private fun <S> g() = run {
        class C<R> { inner class Inner { fun takeSame(i: Inner) {} } }
        C<Long>().Inner()
    }
    fun caller() {
        X<Boolean>().g<String>().takeSame(X<Short>().g<String>())
        X<Boolean>().g<String>().takeSame(X<Boolean>().g<Int>())
        X<Boolean>().g<String>().takeSame(X<Boolean>().g<String>())
    }
}
fun <S> h(s: S): S {
    class C<R>(val r: R) { inner class Inner { fun get(): S = s } }
    return C("x").Inner().get()
}
// CASE: local type params
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun main() {
    val <T> passIt = { t: T -> t }
    passIt(1)
    val <T, U> v = 1
    v.inc()
    val <T> g = { 1 }
    g()
}
// CASE: mismatches every candidate has
// NAMES:
// OTHER COLUMNS: Main.kt:6:6 Main.kt:7:6 Main.kt:8:6
fun <T> h(a: T, b: Int, c: String) = 1
fun <T> h(a: T, b: String, c: String) = 2
fun k(a: Char, b: Int, c: Boolean) = 1
fun k(a: String, b: Int, c: Boolean) = 2
fun t() {
    h(1, true, 3)
    k(1, 1, 1)
    k(1, "", 2)
}
// CASE: bare inner class of a local class
// NAMES:
fun f(y: Any?) {
    class Outer<F> { inner class Inner }
    y as Outer.Inner
}
// CASE: reified type parameter of a type alias
// NAMES:
// OTHER COLUMNS: Main.kt:2:25
class Foo<T>
typealias Alias<reified R> = Foo<R>
// CASE: placeholder call out of bounds as an argument
// NAMES:
interface Key
class BetaKey : Key
interface Element<K : Key>
class Alpha : Element<Key>
class Container<T : Element<K>, K : Key, U : T>
fun someFunc(it: Any?) {}
fun <Q> gen(it: Q) {}
fun main() {
    someFunc(Container<Alpha, BetaKey, _>())
    gen(Container<Alpha, BetaKey, _>())
    someFunc(Container<Alpha, BetaKey, Alpha>())
    val x: Any = Container<Alpha, BetaKey, _>()
}
