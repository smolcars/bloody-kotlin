// CASE: an inner superclass's projected outer argument
// NAMES:
// OTHER COLUMNS: Main.kt:5:30
typealias GIInt = Generic<Int>.Inner
typealias GIStar = Generic<*>.Inner
class Generic<T1> {
    open inner class Inner
    inner class Test2 : GIInt()
    inner class Test3 : GIStar()
    inner class Test3a : Generic<*>.Inner()
}
// CASE: the types of a class's and a constructor's context parameters
// NAMES:
context(c: Unr1)
class A
class B<X> context(c: Unr2, d: X) constructor(i: Int)
class C {
    context(c: Unr3) constructor()
    val p: Int context(c: Unr4) get() = 1
}
// CASE: anonymous function receiver param
// NAMES:
fun <K> id(x: K): K = x
class W(val f: (Int) -> Int)
fun take(f: (Int, String) -> Int) = f(1, "ab")
val w = W(fun Int.(): Int = this + 1)
val i: (Int) -> Int = id(fun Int.(): Int = this * 2)
val v: (Int) -> Int = fun Int.(): Int = this * 3
val t = take(fun Int.(s: String): Int = this + s.length)
// CASE: anonymous function receiver param, 2
// NAMES:
// ONLY OURS: Main.kt:5:43: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:5:43: warning: RETURN_VALUE_NOT_USED_COERCION
fun runWithA(block: context(String) () -> Unit) {}
fun runWithB(block: context(String) (Int) -> Unit) {}
fun test() {
    runWithA(fun String.() {})
    runWithB(fun String.(i: Int) { length + i })
    runWithA(fun () {})
}
// CASE: anonymous function receiver param, 3
// NAMES:
// OTHER COLUMNS: Main.kt:3:18 Main.kt:5:30
fun take(f: (Any) -> Int) = 1
fun take0(f: () -> Int) = 1
val a = take(fun String.(): Int = length)
val b = take0(fun Int.(): Int = this)
val c: (String) -> Int = fun Int.(): Int = this
fun r(): () -> Int = fun Int.(): Int = this
// CASE: stub receiver other extensions
// NAMES:
class A; class B; class C
fun A.two(): C = C()
fun B.two(): C = C()
fun A.one(): C = C()
class Bx<V> {
    fun set(v: V) {}
    fun use(f: (V) -> C) {}
}
fun <P> bx(f: Bx<P>.() -> Unit): Bx<P> = Bx<P>().apply(f)
fun t() {
    bx { use { it.two() }; set(A()) }
    bx { use { it.one() }; set(A()) }
}
// CASE: candidates without their context arguments
// NAMES: -XXLanguage:+CallableReferencesToContextual
class A
class B
context(a: A) val foo2: Int get() = 42
context(b: B) val foo2: Int get() = 42
context(a: A) fun foo4(): Int = 42
context(b: B) fun foo4(): String = "42"
context(s: String) val Int.p3 get() = Unit
fun <T> accept(t: T) {}
fun test() {
    val t21: () -> Int = ::foo2
    val t40 = ::foo4
    val t42: () -> String = ::foo4
    accept<Int.() -> Unit>(Int::p3)
    accept<() -> Unit>(1::p3)
}
// CASE: expected types with context parameters
// NAMES: -XXLanguage:+CallableReferencesToContextual
// OTHER COLUMNS: Main.kt:17:33
class A
class B
fun foo0() {}
context(a: A) fun foo0() {}
context(a: A) val foo2: Int get() = 42
context(b: B) val foo2: Int get() = 42
context(a: A) fun foo4(): Int = 42
context(b: B) fun foo4(): String = "42"
context(s: String) fun f1() {}
fun <T> accept(t: T) {}
fun <A, R> context(context: A, block: context(A) () -> R): R = block(context)
fun test() {
    val t02: context(A) () -> Unit = ::foo0
    context(A()) {
        val t05: context(A) () -> Unit = ::foo0
        val t26: context(A) () -> Int = ::foo2
        val t47: () -> String = ::foo4
    }
    context("") {
        accept<context(String) () -> Unit>(::f1)
    }
}
// CASE: local function without its context
// NAMES:
fun foo() {}
fun test() {
    context(s: String)
    fun foo() {}
    ::foo
}
// CASE: calls of values of context function types
// NAMES:
fun qux(
    f1: context(String, Int) () -> Unit,
    f2: context(String, Int) (Boolean) -> Unit,
    f3: context(String, Int) Boolean.() -> Unit,
    f4: context(String, Int) String.() -> Unit,
    x: context(String) Int.() -> Unit,
) {
    with("") {
        f1(1)
        f2(1, true)
        f3(1, true)
        f4(1)
        x(2)
    }
}
// CASE: dynamic receiver
// NAMES:
// OTHER COLUMNS: Main.kt:10:20
open class C {
    private fun sam(s: Runnable?) {}
}

class K : C() {
    fun dynamic.test() {
        sam(null)
        sam(
            name = null,
            name = null
        )
    }

    fun test() {
        sam(null)
    }
}

val dynamic.p: Int get() = 1
// CASE: extension calls on unresolved receivers
// NAMES:
fun Any.foo1(): (i: Int) -> Unit = {}
fun Any.foo2(x: Int): String = ""
fun t() {
    a.foo1()("1")
    a.foo2("")
    a.foo2(1).zzz
}
// CASE: safe extension calls on unresolved receivers
// NAMES:
fun Any.ab(): Boolean = true
fun t() {
    val z: Boolean = aaa?.ab()
}
// CASE: calls on unresolved receivers and arguments
// NAMES:
// OTHER COLUMNS: Main.kt:6:19 Main.kt:7:18
class Foo
fun <A, B> A.ext(b: B) = b
fun t(foo: Foo) {
    zz.ext(1)
    foo.bar() to foo
    val d = listOf(foo.bar())
    val e = setOf(zz)
}
// CASE: intersection receivers
// NAMES:
interface A
interface B
class C1 : A, B
class C2 : A, B
fun f(x: Any, y: Boolean) {
    val z = if (y) "" else 1
    z.lastIndex
    if (x is Comparable<*> && x is java.io.Serializable) {
        x.uppercase()
    }
    var w = if (y) C1() else C2()
    w.count()
    w += 1
    w++
    x.uppercase()
}
// CASE: lambda cannot-infer names
// NAMES:
// ONLY OURS: Main.kt:12:9: warning: UNUSED_LAMBDA_EXPRESSION
// ONLY OURS: Main.kt:13:9: warning: UNUSED_LAMBDA_EXPRESSION
// ONLY OURS: Main.kt:8:15: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:13:18: UNRESOLVED_REFERENCE
// OTHER COLUMNS: Main.kt:9:7
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class Controller<K>
fun <T1> generate1(lambda: T1.(Controller<T1>) -> Unit): T1 = TODO()
fun consume(f: Controller<String>) {}
fun <R> b(lambda: R.(List<R>) -> Unit) {}
class Box<T> { fun put(t: T) {} }
fun <T> buildBox(f: Box<T>.() -> Unit): Box<T> = Box()
fun main() {
    generate1 { consume(it) }
    b { }
    buildBox {
        { p -> 42 }
        { p -> p }
        { p -> p.length }
        put(1)
    }
    val top = { p -> p }
}
// CASE: lambda parameters past a function type's receiver
// NAMES:
// OTHER COLUMNS: Main.kt:4:31
fun takeLambda1(f: String.() -> String) {}
fun takeLambda2(f: String.(String) -> String) {}
val x1: String.(String) -> String = { str, str2 -> "this" }
val w4: String.() -> String = { x: String, y -> "" }
fun foo(f: (Int) -> Int) {}
fun t() {
    takeLambda2 { str, str2 -> "this" }
    takeLambda1 { x -> "x" }
    foo { x, y -> y.length }
}
// CASE: value called with only invoke functions of other receivers
// NAMES:
fun Int.invoke(a: Int) {}
fun Int.invoke(a: Int, b: Int) {}
class A
fun f(a: A) {
    a()
    a(1)
}
// CASE: function value with a receiver called on another receiver
// NAMES:
// OTHER COLUMNS: Main.kt:3:8 Main.kt:4:9
fun test(fn: String.() -> Unit, g: String.(Int) -> Unit) {
    1.fn()
    1.(g)(2)
    11.(g)()
    "".fn()
}
// CASE: protected member on a nullable receiver
// NAMES:
// OTHER COLUMNS: Main.kt:11:11
open class Base {
    protected fun foo() {}
    protected var x: Int = 1
    var y: Int = 1
        protected set
}
class Derived : Base() {
    fun baz(x: Base?) {
        x.foo()
        x.x = x.x + 1
        x.y = 2
        x.bar()
    }
}
// CASE: an extension's receiver fixes its type variables first
// NAMES:
fun bar(): String? = null
val nullableInt: Int? = null
fun test(x: HashMap<String, Int>) {
    x[bar()] = 1
    x[""] = nullableInt
}
// CASE: this outside any class
// NAMES:
// OTHER COLUMNS: Main.kt:4:22
fun f() {
    this
}
val String.bd = this + "!"
class B(other: B? = this)
fun g(h: Any) {}
fun k() = g { -> this }
// CASE: type parameters of a property without a receiver
// NAMES:
// OTHER COLUMNS: Main.kt:7:14
val <T> a = 1
val <T> List<T>.b get() = size
open class A {
    open val p: Int = 1
}
class B : A() {
    override val <T> p: Int = 2
}
var <T> c: Int
    get() = 1
    set(v) {}
// CASE: this.p in a class header, of a property with a field
// NAMES:
open class B(x: Any?)
class C1(val z: Int) : B(this.z)
class C2 : B(this.g) { val g get() = 1 }
class C3 : B(this.l) { lateinit var l: String }
open class P(val w: Int) : B(1)
class C4 : P(this.w)
class C5 : B(this.y) { val y = 1 }
class C6 : B(this.v) { var v: Int; init { v = 1 } }
class C7 {
    val p = 1
    constructor(x: Int)
    constructor() : this(this.p)
    constructor(a: String, b: Int = this.p) : this(1)
}
class C8 : B(this.f()) { fun f() = 1 }
class C9 : B(this@C9.y) { val y = 1 }
class C10 : B(this.d) { val d by lazy { 1 } }
// CASE: inner class value read from the same projected receiver
// NAMES:
class Outer<E> {
    inner class Inner
    fun bar(): Inner = Inner()
    fun set(inner: Inner) {}
}
fun f(outer: Outer<out String>, other: Outer<out String>, x: Outer<String>.Inner) {
    outer.set(outer.bar())
    outer.set(other.bar())
    outer.set(x)
    outer.set(outer.Inner())
    outer.set(other.Inner())
}
// CASE: arguments for a parameter a receiver's projection makes Nothing
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class TestDummyClass<T> {
    fun testFun(t: T) {}
}
fun interface CustomRunnable { fun run() }
fun more(t: TestDummyClass<out CustomRunnable>) {
    t.testFun { Unit }
    t.testFun(CustomRunnable { Unit })
    t.testFun(object : CustomRunnable {
        override fun run() {}
    })
}
// CASE: calls of hidden members through an implicit receiver
// NAMES:
open class A {
    @Deprecated("hidden", level = DeprecationLevel.HIDDEN)
    open fun memberFun() {}
    @Deprecated("hidden", level = DeprecationLevel.HIDDEN)
    private fun privateFun() {}
    fun foo() {
        memberFun()
        privateFun(1)
    }
}
class B : A() {
    fun g() {
        privateFun()
    }
}
// CASE: overloads on a receiver a DSL marker hides
// NAMES:
// OTHER COLUMNS: Main.kt:13:10 Main.kt:15:14
@DslMarker
annotation class Ann
@Ann
class A
fun A.f(x: Short): Short = x
fun A.f(x: Long): Long = x
@Ann
class B
fun foo(x: A.() -> Unit) {}
fun bar(x: B.() -> Unit) {}
fun test() {
    foo {
        f(1)
        bar {
            f(1)
        }
    }
}
// CASE: a suppressed use of a shadowed receiver
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class A { fun a() {}; val p = 1 }
fun with1(f: context(A) () -> Unit) {}
class C {
    fun A.before() { with1 { a(); p } }
    @Suppress("RECEIVER_SHADOWED_BY_CONTEXT_PARAMETER") fun A.hidden() { with1 { a(); p } }
    fun A.after() { with1 { a(); p } }
    fun A.statements() {
        with1 { @Suppress("RECEIVER_SHADOWED_BY_CONTEXT_PARAMETER") a() }
        @Suppress("RECEIVER_SHADOWED_BY_CONTEXT_PARAMETER") with1 { a() }
        with1 { a() }
    }
}
// CASE: ambiguous receiver
// NAMES:
// OTHER COLUMNS: Main.kt:6:6 Main.kt:7:6 Main.kt:8:6
fun f(a: Any, b: String) = 1
fun f(a: String, b: Any) = 2
fun Any.ext() {}
fun <T> T.gen() {}
fun test() {
    f("", "").ext()
    f("", "").gen()
    f("", "").length
}
// CASE: unresolved type
// NAMES:
fun Any.ext() {}
fun <T> T.gen() {}
fun test(y: Unresolved) {
    y.ext()
    y.gen()
    y.let { it.length }
}
// CASE: lambda of an inapplicable candidate
// NAMES:
// OTHER COLUMNS: Main.kt:7:6
fun f(a: Any, b: String) = 1
fun f(a: String, b: Any) = 2
class CheckTypeInv<T>
fun <E> CheckTypeInv<E>.chk() {}
infix fun <T> T.checkType(f: CheckTypeInv<T>.() -> Unit) {}
fun test() {
    f("", "") checkType { chk<Int>() }
    zz() checkType { chk<Int>() }
}
// CASE: implicit recv extension gives way
// NAMES:
class C<T>
fun <T> C<T>.f(x: T) {}
fun <T> T.h(x: T) {}
fun test() {
    with(C<Int>()) {
        with(C<String>()) {
            f(1)
            f("")
            h(1)
        }
    }
}
// CASE: implicit recv extension gives way, 2
// NAMES:
class C<T>
fun <T> C<T>.f(x: T) {}
fun test() {
    with(C<Int>()) {
        with(C<String>()) {
            f(1.0)
        }
    }
}
// CASE: invoke of a function type with an unresolved receiver
// NAMES:
class Bar
fun zbar(body: Unresolved.() -> Unit) = Bar().body()
// CASE: nullable receiver of an extension function value
// NAMES:
// ONLY JETBRAINS: Main.kt:2:7: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:3:8: warning: RETURN_VALUE_NOT_USED
fun bar(doIt: Int.() -> Int, i: Int?) {
    i.doIt()
    "".doIt()
}
// CASE: extension property of this, invoked in a class
// NAMES:
// OTHER COLUMNS: Main.kt:10:19
val Bar.foo1 get() = Foo<Int>()
val <C> C.foo2 get() = Foo<C>()
class Foo<K> {
    operator fun invoke(x: Int) {}
    operator fun <T> invoke(body: () -> Unit) {}
}
class Bar {
    val c1 = foo1(1)
    fun f() { foo2(2) }
    val c3 = foo2 {}
}
// CASE: wrapped plusAssign target of a wrong receiver
// NAMES: -XXLanguage:+ForbidParenthesizedLhsInAssignments
// OTHER COLUMNS: Main.kt:2:9
fun test(l: List<Int>) {
    (l) += 42
}
operator fun <T> Set<T>.plusAssign(x: T) {}
// CASE: contract statements that aren't effects
// NAMES:
// OTHER COLUMNS: Main.kt:12:39 Main.kt:5:21 Main.kt:6:21
import kotlin.contracts.*
@OptIn(ExperimentalContracts::class)
fun test(x: Any) {
    contract {
        callsInPlace()
        true.holdsIn()
    }
}
@OptIn(ExperimentalContracts::class)
fun foo(boolean: Boolean) {
    contract {
        (returns() implies (boolean)) implies (!boolean)
    }
}
// CASE: member extension on a receiver it doesn't take
// NAMES:
class B { fun String.ext() {} }
interface E
fun B.f(e: E) { 1.ext(); e.ext() }
fun g(b: B) { b.run { 1.ext() } }
// CASE: context-sensitive name of a member that doesn't fit, for the extension
// NAMES: -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
// OTHER COLUMNS: Main.kt:10:15 Main.kt:9:12
open class MyClass {
    companion object {
        val myClassProp: MyClass = MyClass()
        val stringProp: String = ""
    }
}
fun t(map: Map<MyClass, Int>): Int? {
    map.get(myClassProp)
    map.get(stringProp)
    return map[stringProp]
}
// CASE: nullable receiver of a type parameter's extension
// NAMES:
// OTHER COLUMNS: Main.kt:4:11 Main.kt:5:11
class A<T : CharSequence?, E2 : T?> {
    fun T.bar() {}
    fun foo(y: E2, z: T?) {
        y.bar()
        z.bar()
    }
}
// CASE: member and top-level extensions of a wrong receiver
// NAMES:
class M
fun M.f() {}
val M.p: Int get() = 1
class A {
    fun M.f() {}
    val M.p: Int get() = 1
    val M.q: Int get() = 1
    fun main() {
        f()
        p
        q
    }
}
// CASE: anonymous function's contexts for leading parameters
// NAMES:
fun foo(f: suspend (String) -> Unit) {}
fun foo2(f: (String) -> Unit) {}
fun fooc(f: context(String) () -> Unit) {}
fun bar() {
    foo(context(s: String) suspend fun () {})
    foo2(context(s: String) fun () {})
    foo2(context(s: Int) fun () {})
    fooc(context(s: Int) fun () {})
}
// CASE: inner superclass without its outer instance
// NAMES:
open class Outer {
    open inner class Inner
    class N : Inner
    companion object : Any(), Inner()
}
class T : Outer.Inner
// CASE: receiver of a type not inferred
// NAMES:
// OTHER COLUMNS: Main.kt:5:13 Main.kt:6:18 Main.kt:7:13
fun <T> foo(): T = TODO()
class B {
    fun <T> fooB(): T = TODO()
}
val b1 = foo().fooB() as B
val b2 = B().fooB().fooB() as B
val b3 = foo().toString()
// CASE: star projection for a reified type parameter
// NAMES:
// OTHER COLUMNS: Main.kt:10:16 Main.kt:11:8 Main.kt:9:14
interface Parent<PT>
class Box<BT: Parent<BT>>(var storage: Array<BT?>)
class Box2<BT>(var storage: Array<BT?>)
inline fun <reified RT: Parent<RT>> Box<RT>.refresh() {}
inline fun <reified RT> Box2<RT>.refresh2() {}
inline fun <reified RT: Parent<RT>> bar(x: Box<RT>) {}
inline fun <reified T> List<Box2<T>>.g() {}
fun test(b: Box<*>, b2: Box2<*>, l: List<Box2<*>>) {
    b.refresh()
    b2.refresh2()
    bar(b)
    l.g()
}
// CASE: an unresolved receiver type in a type argument
// NAMES:
fun <K> foo(x: K) {}
val x3 = foo<Unresolved.() -> Float> { this.toFloat() }
// CASE: implicit receiver of a type parameter of a nullable bound
// NAMES:
// ONLY JETBRAINS: Main.kt:2:5: warning: RETURN_VALUE_NOT_USED
fun <T : String?> T.foo() {
    length
}
// CASE: nullable receiver of a primitive without the property
// NAMES:
// OTHER COLUMNS: Main.kt:3:7
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun v(x: Int?, c: Char?) {
    x.length
    c.code
}
// CASE: error type argument of an extension
// NAMES:
class Out<out T>
fun <T> Out<T>.o() {}
class Inv<T>
fun <T, K> Inv<T>.j(k: K) {}
fun bar(a: Out<Int>, b: Inv<Int>) {
    a.o<Unresolved>()
    b.j<Int, Unresolved>(1)
    b.j<Unresolved, Int>(1)
}
// CASE: extension's type argument out of its bounds
// NAMES:
fun <T : Number> Int.buzz() : Unit {}
fun <T : Number> String.buzz2(t: T) : Unit {}
class K { fun <T : Number> m() {} }
fun test(k: K) {
    1.buzz<String>()
    "".buzz2<String>("")
    k.m<String>()
    with(1) { buzz<String>() }
}
// CASE: infix call of a non-infix member on a nullable receiver
// NAMES:
// ONLY JETBRAINS: Main.kt:3:7: warning: RETURN_VALUE_NOT_USED
class B { fun foo(i: Int) = i; infix fun bar(i: Int) = i }
fun g(y: Int?, b: B?) {
    y plus 1
    b foo 1
    b bar 1
}
// CASE: captures of a call's result as a receiver
// NAMES:
fun test(mapper: Mapper.Impl<*, *>, out: Out<*>, o2: Out<String>, m2: Mapper.Impl<out String, *>, m3: Mapper.Impl<String, Foo<Out<String>>>) {
    mapper.get().bar(out)
    mapper.get().bar(o2)
    m2.get().bar(o2)
    m3.get().bar(o2)
    val g = mapper.get()
    g.bar(out)
    mapper.get().bar(mapper.get().arg2)
}
interface Out<out T> { val arg: T }
abstract class Foo<out R> {
    fun bar(arg: @UnsafeVariance R) {}
    val arg2: R get() = TODO()
}
sealed interface Mapper<out E> {
    sealed interface Impl<out I, F : Foo<Out<I>>> : Mapper<F>
    fun get(): E
}
// CASE: extensions on an unresolved receiver
// NAMES:
fun t1(): Int = zz.plus(1)
fun t2(): Int = zz + 1
fun t3(): Int = zz.to(1)
// CASE: Java class of an unresolved class literal
// NAMES:
fun f() {
    Unresolved::class.java
}
// CASE: calls on a parameter of a lambda of an uninferred receiver
// NAMES:
// OTHER COLUMNS: Main.kt:6:7 Main.kt:7:11 Main.kt:8:21 Main.kt:9:37
fun <R> b(lambda: R.(List<R>) -> Unit) {}
fun <T> T.extension() {}
fun <T> id(t: T): T = t
val <T> T.genericLambda: T.((T) -> Unit) -> Unit get() = {}
fun f() {
    b {
        id(it)
        it.extension()
        genericLambda { it.extension() }
    }
}
// CASE: this() of a receiver its call can't infer
// NAMES:
// ONLY JETBRAINS: Main.kt:6:9: CANNOT_INFER_PARAMETER_TYPE
// OTHER COLUMNS: Main.kt:5:7 Main.kt:8:7
fun <T> T.extension() {}
fun <R> b(lambda: R.(List<R>) -> Unit) {}
fun test5() {
    operator fun <T> T.invoke(): T = this
    b {
        this().extension()
    }
    b {
        this()
    }
}
// CASE: wrong receiver of a lambda's parameter after a builder's lambda
// NAMES:
fun List<Int>.myExt() {}
fun <R> b(first: () -> List<R>, second: (List<R>) -> Unit) {}
fun test() {
    b(
        first = { buildList { add("") } },
        second = { it.myExt() }
    )
    b(first = { buildList { add("") } }) { l -> l.myExt() }
    b(first = { listOf("") }, second = { it.myExt() })
}
// CASE: wrong receiver of a lambda's result
// NAMES:
// OTHER COLUMNS: Main.kt:10:34 Main.kt:11:41 Main.kt:12:21 Main.kt:14:13 Main.kt:8:27 Main.kt:9:19 Main.kt:9:9
interface Owner<O>
interface Box<B>
interface Pack<P>
fun <C> create(lambda: () -> C): C = null!!
fun plain(lambda: () -> Any) {}
fun <U> Owner<Pack<U>>.unpack(): U = null!!
fun test(o: Owner<Box<Any>>, b: Boolean) {
    create<Any> { o.unpack() }
    run { o.unpack() }
    create<Any> { if (b) o.unpack() else null!! }
    create<Any> { return@create o.unpack() }
    plain { o.unpack() }
    create<Any> { o.unpack<Any>() }
    o.unpack()
}
// CASE: if without else
// NAMES:
fun test(c: Boolean, v: Unresolved) {
    val x = if (c) v
    x.foo
    x.bar()
    val y = if (c) zz
    y.foo
}
// CASE: all branches are errors
// NAMES:
fun test(c: Boolean, v: Unresolved) {
    val x = if (c) v else zz
    x.foo
    val y = when { c -> zz; else -> zz }
    y.foo
    val z = if (c) zz else 1
    z.foo
    val t = try { zz } catch (e: Exception) { zz }
    t.foo
    val f = { when (c) { true -> zz; false -> zz } }
    f().foo
}
// CASE: the wording of a scope violation
// REJECT: cannot be called in this context with an implicit receiver: use an explicit receiver if necessary
@DslMarker annotation class Scoped

@Scoped class Outer { fun a() = 1; val p = 1 }
@Scoped class Inner { fun b() = 2 }
fun outer(f: Outer.() -> Unit) {}
fun inner(f: Inner.() -> Unit) {}

fun use() {
    outer {
        inner {
            b()
            a()
            p
            this@outer.a()
        }
    }
}
