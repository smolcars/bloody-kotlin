// CASE: builder out capture arg
// NAMES:
// OTHER COLUMNS: Main.kt:7:30 Main.kt:8:30
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class Inv<T>
interface TI<R> { fun emit(r: R); fun getOut(): Inv<out R> }
fun <R> build(block: TI<R>.() -> Unit): R = TODO()
fun <K> capture(x: Inv<K>): K = TODO()
fun <I> id(x: I): I = x
fun t() {
    build { emit(""); capture(getOut()); Unit }
    build { emit(""); capture(id(getOut())); Unit }
    build<String> { emit(""); capture(id(getOut())); Unit }
}
// CASE: block statics' accidental overrides
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
open class A {
    fun member(x: List<Int>) {}
    companion {
        fun same(x: List<Int>) {}
        fun other(x: List<Int>) {}
        fun overloads(x: List<Int>) {}
    }
}

class B : A() {
    companion {
        fun member(x: List<Int>) {}
        fun same(x: List<Int>) {}
        fun other(x: List<String>) {}
        @JvmOverloads
        fun overloads(x: List<Int>, y: Int = 0) {}
    }
}
// CASE: accidental override
// NAMES:
// OTHER COLUMNS: Main.kt:3:1
interface B1<T> { fun foo(t: T): T }
interface B2<K> { fun foo(t: K): K }
class T4(val a: B1<Int>, val b: B2<Any>): B1<Int> by a, B2<Any> by b
// CASE: objects that use themselves in their superclass's constructor calls
// NAMES:
open class K(val o: Any)
open class Outer(val p: Int) {
    companion object : Outer(p)
    object Nested : Outer(Nested.p)
}
class A { companion object : K(A) }
class B { companion object Key : K(Key.o) }
object O : K(O.o)
class G { companion object : K(this) }
class H { companion object : K(o) }
object P : K(this.o)
// CASE: intersection overrides' visibilities
// NAMES:
// OTHER COLUMNS: Main.kt:6:10
interface J1 { internal val x: Int }
interface J2 { protected val x: Int }
abstract class C1 : J1, J2
open class A2 { protected val v: Int = 1 }
interface I22 { internal val v: Int }
abstract class B22 : A2(), I22
interface J3 { val x: Int }
abstract class C3 : J1, J2, J3
// CASE: abstract members not implemented, one error a class
// NAMES:
interface I {
    fun a()
    fun b()
}
abstract class C {
    abstract fun c()
    abstract fun d()
}
class X : C(), I
// CASE: supertype initialized in interface
// NAMES:
interface A
open class C
interface B : A()
interface D : C()
// CASE: protected constructor outside a super call
// NAMES:
open class A protected constructor(x: Int) {
    public constructor(x: Double) : this(3)
}
open class P private constructor(x: Int) {
    constructor(x: Double) : this(1)
}
class B : A(1) {
    fun f() {
        A(1)
        A(5.0)
        P(1)
    }
}
// CASE: super outside a class
// NAMES:
fun top() {
    super.toString()
}
fun String.ext() {
    super@ext.hashCode()
}
// CASE: enum and sealed class constructors called from outside
// NAMES:
// ONLY JETBRAINS: Main.kt:5:27: PROTECTED_CONSTRUCTOR_NOT_IN_SUPER_CALL
// OTHER COLUMNS: Main.kt:7:9
enum class E { A, B; fun f() = E() }
sealed class S {
    companion object { fun s() = S() }
}
class T : S() { fun t() = S() }
val e = E()
val r = ::E
val s = S()
// CASE: object expression's override of a protected var
// NAMES:
abstract class C {
    protected abstract var x: String
}
interface I {
    val x: String
        get() = TODO()
}
abstract class D : C(), I
val o = object : D() {
    override var x: String = "42"
}
fun f() = object : D() {
    override var x: String = "42"
}
// CASE: overrides of a suspend function and one that isn't
// NAMES:
// OTHER COLUMNS: Main.kt:4:34 Main.kt:5:26 Main.kt:6:30 Main.kt:7:38 Main.kt:8:42
interface A1 { fun foo() }
interface A2 { suspend fun foo() {} }
interface A3 { suspend fun foo() }
class B1 : A1 { override suspend fun foo() {} }
class B2 : A2 { override fun foo() {} }
class B4 : A1, A2 { override fun foo() {} }
class B5 : A1, A2 { override suspend fun foo() {} }
class B9 : A1, A2, A3 { override suspend fun foo() {} }
// CASE: constructor calls and supertypes through a typealias with projections
// NAMES:
// OTHER COLUMNS: Main.kt:10:13 Main.kt:11:20 Main.kt:8:20 Main.kt:9:18
open class C<T>
typealias CStar = C<*>
typealias CIn = C<in Int>
typealias CT<T> = C<T>
val test1 = CStar()
val test2 = CIn()
val test3 = CT<C<*>>()
class Test1 : CStar()
class Test2 : CIn()
val test4 = CT<*>()
class Test5 : CT<*>()
// CASE: variance conflicts in a typealias's expansion
// NAMES:
// OTHER COLUMNS: Main.kt:10:28 Main.kt:11:28 Main.kt:6:19 Main.kt:7:28 Main.kt:8:27 Main.kt:9:28
interface I1<S>
interface Out<out T>
typealias A1<S> = I1<S>
typealias AOut<T> = Out<T>
typealias L<T> = List<I1<T>>
class T1<out S> : A1<S>
class T2<out S> { fun f(): A1<S> = TODO() }
class T3<in S> { fun f(): AOut<S> = TODO() }
class T4<out S> { fun f(): List<A1<S>> = TODO() }
class T5<out S> { fun f(): L<S> = TODO() }
abstract class T6<out S> : List<A1<S>>
// CASE: members of an interface's superclass
// NAMES:
open class AL {
    fun get(i: Int): Any? = i
    val p: Int = 1
}
interface ALE<T> : AL {
    fun f1(index: Int) = get(index)
    fun f2() = p
}
fun g(a: ALE<String>) = a.get(1)
// CASE: constants of a class in Suppress on its supertypes
// NAMES:
const val DIAG = "NOTHING"
interface Super<T : Number>
class C {
    companion object : @Suppress(DIAG) Super<String> {
        const val DIAG = "UPPER_BOUND_VIOLATED"
    }
}
class D : @Suppress(DIAG) Super<String> {
    companion object { const val DIAG = "UPPER_BOUND_VIOLATED" }
}
object O : @Suppress(DIAG) Super<String> { const val DIAG = "UPPER_BOUND_VIOLATED" }
// CASE: constants of an object in the arguments of its superclass
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
const val DIAG = "NOTHING"
open class Super<T : Number>(x: Any?)
fun <T> id(x: T) = x
class C : Super<Int>(@Suppress(DIAG) run { val a: Int = ""; a }) {
    companion object { const val DIAG = "INITIALIZER_TYPE_MISMATCH" }
}
object O : Super<Int>(@Suppress(DIAG) run { val a: Int = ""; a }) { const val DIAG = "INITIALIZER_TYPE_MISMATCH" }
class D {
    companion object : Super<Int>(@Suppress(DIAG) run { val a: Int = ""; a }) { const val DIAG = "INITIALIZER_TYPE_MISMATCH" }
}
open class Base { companion object { const val DIAG = "UPPER_BOUND_VIOLATED" } }
interface I<T : Number>
class E : Base(), @Suppress(DIAG) I<String>
class F { class G : Base(), @Suppress(DIAG) I<String> { companion object { const val DIAG = "NOTHING" } }
  companion object { const val DIAG = "UPPER_BOUND_VIOLATED" } }
// CASE: exposed invisible
// NAMES:
// OTHER COLUMNS: Main.kt:1:1 Main.kt:3:5 Main.kt:4:5
import kotlin.sequences.IndexingSequence
interface I {
    val v: IndexingSequence<String>
    fun f(): IndexingSequence<Int>?
    fun g(x: IndexingSequence<Int>)
}
private fun h(): IndexingSequence<Int>? = null
internal fun i(): IndexingSequence<Int>? = null
// CASE: override setter visibility
// NAMES:
// OTHER COLUMNS: Main.kt:9:18
abstract class A {
    protected open var p: Int
        get() = 1
        set(value) {}
}
class B : A() {
    override var p: Int
        get() = 2
        internal set(value) {}
}
// CASE: in-projected argument call's variable below a common supertype
// NAMES:
fun <T> select(x: T, y: T): T = x
open class Inv<K>
class SubInv<V> : Inv<V>()
fun <K> createInvIn(): Inv<in K> = TODO()
fun <K> createInvOut(): Inv<out K> = TODO()
fun f() {
    val c1 = select(SubInv<Number>(), createInvOut())
    val c3 = select(SubInv<Number>(), createInvIn())
}
// CASE: enum and sealed classes in local classes
// NAMES:
// ONLY OURS: Main.kt:10:14: WRONG_MODIFIER_TARGET
// ONLY OURS: Main.kt:3:14: WRONG_MODIFIER_TARGET
// OTHER COLUMNS: Main.kt:3:14 Main.kt:5:16
fun <T> foo() {
    class L {
        enum class F { A }
        sealed class R
        sealed interface I
    }
}
fun bar() {
    val o = object {
        enum class H { A }
    }
}
// CASE: abstract super call of an intersection
// NAMES:
abstract class A { abstract fun f(): String }
interface I3 { fun f(): String = "" }
interface I4 { fun f(): String = "" }
interface I2 { fun f(): String }
abstract class E : A(), I3
class G : E(), I4 { override fun f(): String = super.f() }
class H : E(), I2 { override fun f(): String = super.f() }
// CASE: a lambda passed on for a fun interface
// NAMES:
fun <T> select(a: T, b: T): T = a
fun consumeTicker(ticker: Ticker?) {}
fun interface Ticker {
    fun tick(num: Int)
}
fun main(flag: Boolean) {
    consumeTicker(select(if (flag) null else { num -> num.dec() }, null))
    consumeTicker(select({ num -> }, null))
}
// CASE: lambda for an interface that isn't a fun interface
// NAMES:
interface W { val x: Int }
fun foo(m: W) {}
fun main() {
    foo { x -> x > 1 }
    foo { x -> x.bar() }
}
// CASE: declared lambda parameters of a fun interface
// NAMES:
// OTHER COLUMNS: Main.kt:8:9
fun interface One<R, P> { fun execute(p: P): R }
fun interface Two<R, P1, P2> { fun execute(p1: P1, p2: P2): R }
fun foo(h: One<*, *>) {}
fun foo(h: Two<*, *, *>) {}
fun bar(h: One<Int, String>) {}
fun bar(h: One<Int, Int>) {}
fun t() {
    foo { i: Int -> i }
    bar { s: String -> 1 }
}
// CASE: abstract function in a class that isn't abstract
// NAMES:
// OTHER COLUMNS: Main.kt:2:14 Main.kt:3:14
class C {
    abstract fun f()
    abstract val p: Int
}
// CASE: override of an enum's name
// NAMES:
// OTHER COLUMNS: Main.kt:3:14 Main.kt:4:14
enum class E {
    A;
    override val name: String = ""
    override val ordinal: Int = 0
}
// CASE: abstract super call with default arguments
// NAMES:
abstract class A { abstract fun foo(a: String = "") }
abstract class B : A() { fun test() { super.foo() } }
// CASE: sealed class constructor call in its code
// NAMES:
sealed class Base {
    fun foo() = Base()
}
// CASE: JvmStatic accessor of an override in an object
// NAMES:
interface I { val p: Int }
object O : I {
    override val p: Int = 0
        @JvmStatic get
}
// CASE: override through the enclosing function's type parameter
// NAMES:
abstract class A {
    open fun <T> f(x: T): T {
        abstract class B : A() {
            abstract override fun <S> f(x: T): S
        }
        abstract class C : A() {
            abstract override fun <S> f(x: S): S
        }
        null!!
    }
}
// CASE: no primary super call
// NAMES:
open class A(i: Int)
class B : A(x) {
    constructor(i: Int) : super(i)
}
class C : A(1) {
    constructor(i: Int) : super(i)
}
class D : A("") {
    constructor(i: Int) : super(i)
}
// CASE: a private override
// NAMES:
// ONLY OURS: Main.kt:8:22: CANNOT_WEAKEN_ACCESS_PRIVILEGE
// OTHER COLUMNS: Main.kt:8:22
open class C {
    internal open fun foo() {}
}
interface T {
    fun foo() {}
}
class F : C(), T {
    private override fun foo() {}
}
// CASE: a nested fun interface's constructor
// NAMES:
class K<T> {
    fun interface I {
        fun foo()
    }
}
fun test() {
    val a = K.I::class
    val b = K<Any>::I
}
// CASE: closest corresponding supertype
// NAMES:
interface X<T>
interface A : X<String>
interface B : A, X<Int>
fun foo(x: B) {
    val y: X<Int> = x
}
// CASE: private abstract member
// NAMES:
abstract class AB {
    private abstract fun f()
}
class D : AB()
// CASE: function type supertypes
// NAMES:
class A : () -> Unit()
class C : (Int) -> Unknown
class D : (Int) -> Unknown()
// CASE: JvmExposeBoxed on a sealed class's constructors
// NAMES:
@file:OptIn(ExperimentalStdlibApi::class)
@JvmInline
value class IC(val s: String)
sealed class S @JvmExposeBoxed constructor(ic: IC) {
    @JvmExposeBoxed
    constructor(ic: IC, i: Int) : this(ic)
}
@JvmExposeBoxed
sealed class P(ic: IC)
abstract class A @JvmExposeBoxed constructor(ic: IC)
