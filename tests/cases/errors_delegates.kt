// CASE: a delegate call with an unresolved type argument
// NAMES:
// OTHER COLUMNS: Main.kt:7:27
import kotlin.reflect.KProperty
class Delegate<F> {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): String = ""
    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: String) {}
}
fun test(p: Delegate<Int>) {
    val a by Delegate<Unr>()
    var b by (Delegate<List<Unr>>())
    val c by p
}
// CASE: type param delegate
// NAMES:
// OTHER COLUMNS: Main.kt:1:18 Main.kt:2:26
fun f1(a: Any) { val x by a }
fun <T : Any> f2(a: T) { val x by a }
// CASE: a var implemented by a val of another type
// NAMES:
interface IVarNumber { var y: Number }
interface IVarAny { var y: Any }
open class CAny { val y: Any = 20 }
open class CNumber { val y: Number = 20 }
class A : CAny(), IVarNumber
class B : CNumber(), IVarAny
class D : CNumber(), IVarNumber
// CASE: defaults inherited by a hiding member
// NAMES:
// OTHER COLUMNS: Main.kt:8:5
interface I {
    fun g(x: Int = 1)
}
interface J {
    fun g(x: Int = 2)
}
abstract class K : I, J {
    fun g(x: Int) {}
}
// CASE: same erasure
// NAMES:
// OTHER COLUMNS: Main.kt:7:1
interface Foo<T> {
    fun foo(l: List<T>)
}
interface Bar<T> {
    fun foo(l: List<T>)
}
class Baz(f: Foo<String>, b: Bar<Int>) : Foo<String> by f, Bar<Int> by b
// CASE: bridges
// NAMES:
// OTHER COLUMNS: Main.kt:3:1
interface B1<T> { fun foo(t: T): T }
interface B2<K> { fun foo(t: K): K }
class T3(val a: B1<Int>, val b: B2<Number>): B1<Int> by a, B2<Number> by b
// CASE: same member
// NAMES:
interface B1<T> { fun foo(t: T): T }
interface B2<K> { fun foo(t: K): K }
class T5(val a: B1<Int>, val b: B2<Int>): B1<Int> by a, B2<Int> by b
class T6<T>(val a: B1<T>, val b: B2<T>): B1<T> by a, B2<T> by b {
    override fun foo(t: T): T = t
}
// CASE: delegated property operators
// NAMES:
// ONLY OURS: Main.kt:10:25: DELEGATE_SPECIAL_FUNCTION_MISSING
// ONLY JETBRAINS: Main.kt:10:25: DELEGATE_SPECIAL_FUNCTION_AMBIGUITY
// OTHER COLUMNS: Main.kt:10:14 Main.kt:13:13
import kotlin.reflect.KProperty
class D { operator fun getValue(t: Any?, p: KProperty<*>): Int = 1 }
class E { operator fun getValue(t: String, p: KProperty<*>): Int = 1 }
class Box<T> { operator fun getValue(t: Any?, p: KProperty<*>): T = TODO() }
fun <T> box(): Box<T> = Box()
val a: Int by D()
var b: Int by D()
val c: Int by E()
abstract class F {
    abstract val d: Int by TODO()
    abstract val e
}
val g by box()
// CASE: smart cast of a property read by its name
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
import kotlin.reflect.KProperty
class D { operator fun getValue(t: Any?, p: KProperty<*>): Any = "" }
var top: String? = null
class X {
    var x: String? = null
    fun fn() {
        if (x != null) x.length
        if (top != null) top.length
        val d by D()
        if (d is String) d.length
    }
}
// CASE: value with no invoke called by its name
// NAMES:
// ONLY OURS: Main.kt:6:5: FUNCTION_EXPECTED
// ONLY JETBRAINS: Main.kt:6:5: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:6:5: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:6:5: UNRESOLVED_REFERENCE_WRONG_RECEIVER
class A(val p: Int)
fun f(i: Int, a: A) {
    i()
    (i)()
    a.p()
    1()
}
// CASE: top-level vals assigned by the initializers after them
// NAMES:
val g: Int
val r = g
val h = 1.also { g = 2 }
val h2 = 1.also { g = 3 }
var v: String
val q = run { v = "a"; 1 }
val i: Int
val j by lazy { i = 2; 1 }
val u: Int
fun f() { u = 1 }
// CASE: inapplicable candidates by their declared parameter types
// NAMES:
// OTHER COLUMNS: Main.kt:10:25
class In<in T> {
    fun f(t: T) {}
    fun f(t: Int) = t
}
class A<T1, T2> {
    constructor(x: T1, y: T2)
    constructor(x: T1, y: Int) : this(x, "")
    constructor(x: T1, y: T2, z: String) : this(y, x)
}
fun test(x: In<*>) = x.f("1")
// CASE: an outer implicit receiver's function that fails by its arguments
// NAMES:
@DslMarker annotation class M
@M class A
@M class B
fun A.ext(x: Int) {}
fun a(f: A.() -> Unit) {}
fun b(f: B.() -> Unit) {}
class C
fun C.cx(x: Int) {}
fun C.run() {
    "".apply { cx("") }
    1.apply { cx() }
    a { b { ext("") } }
    a { cx("") }
}
// CASE: smart casts of when subjects and delegated locals that aren't stable
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
import kotlin.reflect.KProperty
interface Ctx
class CtxImpl : Ctx {
    fun doJob(a: Int) {}
    fun doJob(s: String) {}
}
open class Test(open val ctx: Ctx) {
    fun test() {
        when (ctx) {
            is CtxImpl -> ctx.doJob(2)
        }
    }
}
class D {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): Any? = 42
}
fun f() {
    val x: Any? by D()
    if (x is Int) {
        x.inc()
    }
}
// CASE: star bounded by another type argument
// NAMES:
interface Out<out T> { val arg: T }
abstract class Foo<out R> { fun bar(arg: @UnsafeVariance R) {} }
sealed interface Mapper<out E> {
    sealed interface Impl<out I, F : Foo<Out<I>>> : Mapper<F>
    fun get(): E
}
fun test(m: Mapper.Impl<String, *>, out: Out<*>, s: Out<String>) {
    val f: Foo<Out<String>> = m.get()
    m.get().bar(s)
    m.get().bar(out)
}
// CASE: override of a member delegation implements
// NAMES:
// OTHER COLUMNS: Main.kt:15:14 Main.kt:18:14
interface IA {
    fun foo(): Number
}
interface IB : IA {
    override fun foo(): Int
}
object AImpl : IA {
    override fun foo() = 42
}
abstract class C : IA by AImpl, IB
class D : C() {
    override fun foo(): Double = 3.14
}
class E : C(), IB {
    override fun foo(): Double = 3.14
}
class F : C() {
    override fun foo(): String = ""
}
// CASE: plusAssign chosen by an anonymous function's result
// NAMES:
open class A
operator fun <T> T.plus(x: (T) -> Int) = A()
operator fun <T> T.plusAssign(x: (Int) -> T) {}
fun <T> id(x: T) = x
fun main() {
    var v = A()
    v += id(fun(total): A { return A() })
    v += fun(total): A { return A() }
    v += id { total: Int -> A() }
    v += id(fun(total) = A())
}
// CASE: implicit delegation that can't be called
// NAMES:
// OTHER COLUMNS: Main.kt:14:30 Main.kt:6:32
open class B3 {
    private constructor()
}
class A3 : B3 {
    constructor()
    constructor(x: Int) : super()
}
class A {
    open inner class Inner
    class Nested : Inner {
        constructor()
    }
    class Nested2 : Inner {
        constructor() : super()
    }
}
// CASE: variable out of its bound by another's fixation
// NAMES:
// OTHER COLUMNS: Main.kt:6:9 Main.kt:7:10 Main.kt:8:25
interface Out<out E>
fun <S : Out<T>, T : CharSequence> foo(x: (S) -> Unit) {}
fun <S : List<T>, T : CharSequence> foo6(x: (S) -> Unit) {}
fun <S : Out<T>, T : CharSequence> mk(): S = null!!
fun bar() {
    foo { x: Out<Any> -> }
    foo6 { x: List<Int> -> }
    val x: Out<Any> = mk()
    foo { x: Out<String> -> }
}
// CASE: inapplicable candidates by their defaults
// NAMES:
// OTHER COLUMNS: Main.kt:9:11
fun o(arg: String, vararg args: String) = 1
fun o(arg: String, vararg args: String, flag: Boolean = true) = 2
fun f(a: Int) = 1
fun f(a: Int, b: Int = 2) = 2
fun h(a: Int, b: String = "") = 1
fun h(a: Int, c: Int = 2) = 2
val t1 = o("", args = "")
val t2 = f("")
val t3 = h("")
// CASE: const val with a delegate
// NAMES:
// OTHER COLUMNS: Main.kt:3:22
import kotlin.reflect.KProperty
class D { operator fun getValue(t: Any?, p: KProperty<*>): Int = 1 }
const val x: Int by D()
// CASE: builder variable tied by the receiver of an extension
// NAMES:
fun test() {
    val buildee = build {
        setTypeVariable(DifferentType())
        consumeBuildeeReceiver()
    }
    val exact: Buildee<TargetType> = buildee
    val other = build {
        setTypeVariable(DifferentType())
        this.consumeBuildeeReceiver()
    }
    val exact2: Buildee<TargetType> = other
}
class TargetType
class DifferentType
class Buildee<TV> {
    fun setTypeVariable(value: TV) {}
}
fun Buildee<TargetType>.consumeBuildeeReceiver() {}
fun <PTV> build(instructions: Buildee<PTV>.() -> Unit): Buildee<PTV> = Buildee<PTV>().apply(instructions)
// CASE: infix call of a member hidden by an extension
// NAMES:
// OTHER COLUMNS: Main.kt:2:1
class A { fun div(x: Int) = 1 }
fun A.div(x: Int) = 2
fun t(a: A, l: List<Int>) {
    l forEach { }
    a div 1
}
// CASE: member of a projected receiver bounded by its capture
// NAMES:
// OTHER COLUMNS: Main.kt:5:10 Main.kt:6:10 Main.kt:7:10 Main.kt:8:10
interface Foo<B : Foo<B>> { fun <T : B> bar(t: T) }
interface Box<X> { fun <T : X> put(t: T) }
fun t(f1: Foo<*>, f2: Foo<*>, b: Box<out Number>, n: Int, s: Box<*>) {
    f1.bar(f2)
    b.put(n)
    b.put(1)
    s.put("")
    b.put(null)
}
// CASE: lambda of an error result among overloads by its result
// NAMES:
// OTHER COLUMNS: Main.kt:2:25
fun f(seq: Sequence<String>) {
    val x = seq.flatMap { it.length2 }
}
// CASE: property delegated to an object expression with operators
// NAMES:
import kotlin.reflect.KProperty
class Holder {
    var delegated by object {
        operator fun getValue(thisRef: Any?, desc: KProperty<*>) = "test"
        operator fun setValue(thisRef: Any?, desc: KProperty<*>, value: String) {}
    }
}
val top by object { operator fun getValue(thisRef: Any?, desc: KProperty<*>): Int = 4 }
// CASE: delegated members that differ in type parameters
// NAMES:
interface A { fun a(arg: Int) }
interface B { fun <T> a(arg: Int) }
class AB(val a: A, val b: B) : A by a, B by b {}
interface A2 { fun a(arg: Int) }
class C(val a: A, val a2: A2) : A by a, A2 by a2
// CASE: getValue of the wrong type
// NAMES:
// OTHER COLUMNS: Main.kt:5:25
import kotlin.reflect.KProperty
operator fun String.getValue(a: Any?, p: KProperty<*>) = this
val test2: Int by "OK"
class C { val m: Int by "OK" }
fun f() { val l: Int by "OK" }
val v: Int = "OK"
// CASE: object delegating to itself
// NAMES:
interface A {
    fun foo(): Int
    val bar: String
}
object B : A by B
object C : A by B
object D : A by D {
    override fun foo() = 1
    override val bar = ""
}
