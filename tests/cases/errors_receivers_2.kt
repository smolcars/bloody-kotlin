// CASE: an implicit receiver as a called lambda's first argument
// NAMES:
class Foo(a: Any) {
    constructor(): this({ data: Int -> }())
    constructor(x: Int): this({ data: Foo -> }())
    fun f() { { data: Int -> }() }
    fun g() { { data: Foo -> }() }
    fun h(m: (Foo) -> Unit) { m() }
    fun i() { ({ data: Foo -> })() }
    fun j() { with(1) { { d: Foo -> }() } }
    fun k() {
        with("s") { { d: Int -> }() }
    }
    fun l() { (fun(d: Foo) {})() }
}
fun Int.ext() { { d: Int -> }() }
fun top() { { data: Int -> }() }
// CASE: an implicit receiver's property read on another
// NAMES:
// ONLY JETBRAINS: Main.kt:10:11: warning: RETURN_VALUE_NOT_USED
class A {
    val foo: B.() -> Unit get() = {}
    val bar: B.(Int) -> Int get() = { it }
}
class B
fun test(a: A, b: B) {
    with(a) {
        b.foo
        (b.foo)()
        b.bar
        b.foo()
    }
}
// CASE: an extension property of another receiver invoked
// NAMES:
class A
class B
val A.foo: B.() -> Unit get() = {}
fun test(a: A, b: B) {
    with(b) {
        a.(foo)()
        (foo)()
        (foo)(a)
    }
}
// CASE: extensions of other receivers
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class C<A> { companion object }
class G<A> { companion object }
class NG { companion object }
fun C.Companion.extFoo() { }
fun G.Companion.foo() { }
fun NG.Companion.foo() { }
fun test() {
    C<*>?::extFoo
    G<*>::foo
    C<*>::toString
}
// CASE: explicit receiver invoking an implicit receiver's extension property
// NAMES:
class A
class B
class C
val A.foo: B.() -> Unit get() = {}
class D {
    val B.bar: C.() -> Unit get() = {}
}
fun test(a: A, b: B, c: C, d: D) {
    with(a) { b.foo() }
    with(d) { with(b) { c.bar() } }
    with(d) { with(b) { with(c) { bar() } } }
    with(b) { a.foo() }
}
// CASE: protected member of the dispatch receiver in an extension of its superclass
// NAMES:
open class K<S>(val tag: S) { protected fun kb(): S = tag }
class KSub : K<String>("sub") {
    fun K<Int>.use(): String = kb()
    fun K<Int>.kb(x: Int): Int = x
    fun K<Int>.use2(): String = kb()
}
// CASE: invoke of a context function type's subclass
// NAMES:
class A
class Test1 : context(A) () -> Unit {
    override fun invoke(p1: A) {}
}
fun usage() {
    Test1()(A())
    with(A()) {
        Test1()()
    }
}
// CASE: context-sensitive ambiguity of locals
// NAMES: -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
enum class Sample { FIRST, SECOND }
fun mk() = Sample.SECOND
fun b(s: Sample) { val FIRST = Sample.SECOND; when (s) { FIRST -> 1; else -> 0 } }
fun c(s: Sample) { val FIRST: Sample = Sample.SECOND; when (s) { FIRST -> 1; else -> 0 } }
fun d(s: Sample) { val FIRST = mk(); when (s) { FIRST -> 1; else -> 0 } }
fun e(s: Sample) { var FIRST = Sample.SECOND; when (s) { FIRST -> 1; else -> 0 } }
fun f(s: Sample, FIRST: Sample) { when (s) { FIRST -> 1; else -> 0 } }
// CASE: property invoked past a function without its context
// NAMES:
class A
class RA
class RB
context(a: A)
fun foo3(): RA = RA()
val foo3: () -> RB
    get() = { RB() }
fun usage2() {
    val t3: RB = foo3()
}
context(a: A)
fun usage() {
    val t3: RA = foo3()
}
// CASE: receiver passed to a function value without one
// NAMES:
// ONLY JETBRAINS: Main.kt:2:7: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:2:10
fun f(g: (Int) -> Int) {
    2.(g)(2)
}
// CASE: invoke needing a nested class's outer receiver
// NAMES:
class Manager {
    class Task(val callback: Manager.() -> Unit) {
        fun run() {
            callback()
        }
    }
}
// CASE: context argument for a type parameter that two values fit
// NAMES:
class A
class B
context(s: String)
fun foo2(argS: String) = A()
context(t: T)
fun <T> foo2(argT: T) = B()
context(i: Int)
fun test0() { val b: B = foo2(42) }
context(s: String, i: Int)
fun test2() { val b = foo2(42) }
// CASE: explicit context arguments need ExplicitContextArguments
// NAMES:
// ONLY JETBRAINS: Main.kt:9:5: NO_CONTEXT_ARGUMENT
// OTHER COLUMNS: Main.kt:6:17 Main.kt:7:20 Main.kt:7:29 Main.kt:8:32 Main.kt:9:17
class A
class B
context(a: A) fun needsA() {}
context(a: A, b: B) fun needsBoth() {}
fun explicit() {
    needsA(a = A())
    needsBoth(a = A(), b = B())
    context(A()) { needsA(a = A()) }
    needsA(c = A())
}
// CASE: wrong receiver type param
// NAMES:
// ONLY OURS: Main.kt:14:5: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:15:51: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:11:22: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:14:14 Main.kt:17:35 Main.kt:4:14 Main.kt:8:14
fun String.foo(): Int = 1
fun <T> g1(r: T) { r.foo() }
fun <T> g2(r: T): Int {
    val i = r[1]
    return i
}
fun <T : Any> g3(r: T): Int {
    val i = r[1]
    return i
}
fun <T> g4(r: T) { r.lines() }
fun g5(r: Any) { r[1] }
fun g6(k: Int) {
    sequence {
        val references = MutableList234(k) { it }.apply { }
        fun mark(): Int {
            val index = references[1]
            return index
        }
        yield(1)
    }
}
