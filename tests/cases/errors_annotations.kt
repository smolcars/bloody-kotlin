// CASE: star import of an object's inherited members
// NAMES:
// ONLY OURS: Main.kt:13:31: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:13:31: INVISIBLE_REFERENCE
// OTHER COLUMNS: Main.kt:2:1
package p
import p.MyObject.*
interface MyInterface<T> {
    val foo: T? get() = null
    fun ff(): Int = 1
}
abstract class Base { val bp = 1; private val priv = 2 }
object MyObject : Base(), MyInterface<Int>
annotation class Ann(val x: Int)
@Target(foo)
annotation class A
@Ann(foo) fun f() {}
fun g() = foo!! + ff() + bp + priv
// CASE: constness of arguments past the parameters
// NAMES:
annotation class Anno(val value: String)
val nc = 1
fun foo() = 1
@Anno("", sit-amet, nc, "dolor", ipsum::class) fun f1() {}
@Anno("", foo()) fun f2() {}
@Anno("", intArrayOf(nc, 2)) fun f3() {}
@Anno("", [nc]) fun f4() {}
// CASE: positional arguments past a Java annotation's elements
// NAMES:
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
@Retention(RetentionPolicy.RUNTIME, 1) annotation class A
// CASE: a companion's members in its supertypes' annotations
// NAMES:
@Target(AnnotationTarget.CLASS, AnnotationTarget.TYPE)
annotation class Anno(val value: Int)
abstract class Super(c: Int)
interface I
class C {
    object N { const val n = 1 }
    @Anno(inner)
    companion object : @Anno(inner) Super(1), @Anno(N.n) I {
        const val inner = 1
    }
}
// CASE: annotations of an inner typealias's type
// NAMES:
@Target(AnnotationTarget.TYPE, AnnotationTarget.TYPEALIAS)
annotation class Anno(val value: Int)
const val CONST = 1
class C {
    val CONST = "str"
    typealias A = @Anno(CONST) String
    inner typealias B = @Anno(CONST) String
}
// CASE: a function's name as an annotation argument
// NAMES:
fun String.abc(): String = this
fun foo(): String = ""
@Deprecated("x".abc) fun t1() {}
@Deprecated(foo) fun t2() {}
@Deprecated("x" + foo) fun t3() {}
@Deprecated("x".nope) fun t4() {}
// CASE: return and throw as annotation arguments
// NAMES:
@file:Some(return x)
annotation class Some(val value: Int)
const val x = 42
@Some(return x) class C
@Some(throw Exception()) val p = 1
fun h() { @Some(return) val y = 1 }
// CASE: type parameters in annotation arguments
// NAMES:
// ONLY OURS: Main.kt:6:11: ANNOTATION_ARGUMENT_MUST_BE_CONST
// ONLY OURS: Main.kt:9:7: ANNOTATION_ARGUMENT_MUST_BE_CONST
import kotlin.reflect.KClass
annotation class Anno(val k: KClass<*>)
class A<T> {
    fun f(@Anno(T::class) x: Int) {}
    fun <U> h(@Anno(U::class) x: Int) {}
    @Anno(T::class) class N
    inner class I(@Anno(T::class) val y: Int)
}
@Anno(T::class) class B<T>(@Anno(T::class) val q: Int)
// CASE: JvmOverloads on accessors
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
interface Test {
    @get:JvmOverloads val d: Int
    @set:JvmOverloads var e: Int
}
class C { @get:JvmOverloads val d: Int = 1 }
abstract class D { @get:JvmOverloads abstract val d: Int }
fun loc() { class L { @get:JvmOverloads val d: Int get() = 1 } }
// CASE: annotation args after space
// NAMES:
annotation class A(val s: String)
@A ("x") fun f() {}
fun g(x: Int) {
    @A ("y") val y = x
    val z = @A ("q") y
}
// CASE: annotation args after space, 2
// NAMES:
annotation class A(val s: String)
@A
("x") fun f() {}
// CASE: annotation args after space, 3
// NAMES:
annotation class A(val s: String)
@A (1) fun f() {}
// CASE: annotation args after space, 4
// NAMES:
annotation class B
fun f() {
    @B (first, second) val x = 1
}
// CASE: annotation args after space, 5
// NAMES:
// OTHER COLUMNS: Main.kt:2:16
annotation class C(val s: String)
@C(s = "", t = missing) fun f() {}
// CASE: array literals outside annotations
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
annotation class Ann(val x: IntArray)
annotation class B(val x: IntArray = [1], val a: Ann = Ann([3]))
annotation class N(val a: Ann, val b: Array<String> = ["a"])
@B([1, 2]) fun h() {}
@B(a = Ann([4])) fun g() {}
@N(Ann([1]), ["x", "y"]) fun i() {}
fun f(x: Int) {
    val a: IntArray = intArrayOf()
    val b = [1, 2]
    if (x == 1) [3]
    @B([5]) val c = 1
}
class C {
    val p: IntArray get() = [8]
    companion object { fun t(): Array<Int> { return [1, 2, 3] } }
}
// CASE: array literals call the stdlib's factories
// NAMES:
annotation class Anno(val a: Array<String> = [""], val b: IntArray = [])
@Anno([], []) fun test() {}
fun arrayOf(): Array<Int> = TODO()
fun intArrayOf(): Array<Int> = TODO()
fun local() {
    val a1: IntArray = [1, 2]
    val s1: Array<String> = [""]
}
// CASE: array literals typed outside annotations
// NAMES:
annotation class Foo(val arr: Array<String>)
fun takeInts(a: IntArray) {}
fun <R> myRun(f: () -> R): R = f()
fun test() {
    Foo(["42"])
    Foo([])
    takeInts([42])
    takeInts(myRun { [42] })
    val a: IntArray = [42]
    val b: IntArray = [1.0]
    takeInts(myRun { val x: IntArray = [42]; x })
}
// CASE: targets that don't resolve
// NAMES:
// OTHER COLUMNS: Main.kt:6:10
@Target(AnnotationTarget.EXPRESSION)
@Retention(AnnotationRetention.SOURCE)
annotation class M
@Target((@M AnnotationTarget).FIELD)
annotation class Parenthesized
@Target((kotlin).annotation.AnnotationTarget.FIELD)
annotation class ParenthesizedPackage
@Target((@M kotlin).annotation.AnnotationTarget.FIELD)
annotation class AnnotatedPackage
@Target(AnnotationTarget.CLASS, (@M kotlin).annotation.AnnotationTarget.FIELD)
annotation class ClassOnly
class K {
    @Parenthesized
    @ParenthesizedPackage
    @AnnotatedPackage
    @ClassOnly
    val field = 1
}
// CASE: repeated annotations of accessors
// NAMES:
annotation class Ann
@get:Ann
@set:Ann
var p1: Int = 42
    @Ann get
    @Ann set
@get:Ann
val p2: Int = 42
    @get:Ann get
class B(
    @all:Ann
    @setparam:Ann
    var t: Int,
    @get:Ann
    @all:Ann
    val w: Int,
)
@get:Ann
val p3: String
    @Ann get() = "foo"
// CASE: elements of an annotation's array
// NAMES:
// OTHER COLUMNS: Main.kt:9:12
annotation class AnnoString(val args: Array<String>)
@Repeatable annotation class AnnoInt(vararg val args: Int)
@Repeatable annotation class AnnoStrings(val args: Array<String>)
fun skip() {}
fun <T> consume(it: T) {}
fun const42() = 42
@AnnoInt(*[fun() {}])
@AnnoInt(*[::const42])
@AnnoInt(*[::consume])
@AnnoInt({})
fun a() = Unit
@AnnoString([::skip])
@AnnoStrings([fun() = 42])
@AnnoStrings([{}])
fun b() = Unit
// CASE: CL based annotation resolution
// NAMES: -XXLanguage:+CollectionLiteralsBasedAnnotationResolution
annotation class Anno(val arr: Array<String> = ["!"])
class NonAnno(itr: Iterable<String> = ["1", "2", "3"])
@Anno([])
fun test(): String {
    val set: Set<Int> = [42]
    val a: List<Int> = [1]
    val b = [1, 2]
    val c: IntArray = [1]
    val e: String = []
    return ['a', 'b', 'c']
}
// CASE: this in a default value
// NAMES:
// OTHER COLUMNS: Main.kt:5:34
annotation class Baz(
    val c: IntArray = [this],
    val d: Int = this,
    val e: IntArray = [1, this],
    val g: String = this.toString(),
)
// CASE: literals in an unresolved literal
// NAMES: -XXLanguage:+CollectionLiterals
annotation class StringAnno(vararg val args: String)
@StringAnno(*[[[]]])
fun a() = Unit
@StringAnno(*[[[1]]])
fun b() = Unit
@StringAnno(*[[[[]]]])
fun d() = Unit
// CASE: a callable reference in an annotation's literal
// NAMES: -XXLanguage:+CollectionLiterals -XXLanguage:+CollectionLiteralsBasedAnnotationResolution
fun skip() {}
annotation class Strs(val e: Array<String> = [::skip])
annotation class Ints(val e: IntArray)
@Ints([::skip])
fun f() {}
// CASE: hidden invoke gives way
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
class C2

class Outer {
    class C2 private constructor() {
        @Deprecated("", level = DeprecationLevel.HIDDEN)
        companion object {
            operator fun invoke() { }
        }
    }

    fun test() {
        C2()
    }
}
// CASE: deprecations of implicit invokes
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
@Deprecated("", level = DeprecationLevel.ERROR)
class B private constructor() {
    companion {
        operator fun invoke() { }
    }
}

object Obj {
    operator fun invoke() { }
}

@Deprecated("", level = DeprecationLevel.ERROR)
typealias TObj = Obj

fun test() {
    B()
    TObj()
}
// CASE: interface block @JvmField
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
interface I1 {
    companion {
        @JvmField
        val x = 1
        @JvmField
        val y = 1
    }
}

interface I2 {
    companion {
        @JvmField
        val x = 1
    }
    companion object {
        val y = 1
    }
}

interface I3 {
    companion {
        @JvmField
        private val x = 1
    }
}
// CASE: aliased imports and literal arguments
// NAMES:
// ONLY OURS: Main.kt:24:19: TYPEALIAS_EXPANDS_TO_COMPILER_REQUIRED_ANNOTATION_ERROR
import kotlin.Deprecated as Dep
import kotlin.annotation.Target as Tgt

const val VERSION = "99.9"
const val NAME = "n"

@SinceKotlin(VERSION) fun sinceConst() {}
@SinceKotlin("99.9") fun sinceLiteral() {}
@JvmName(NAME) fun jvmNameConst() {}

fun use() {
    sinceConst()
    sinceLiteral()
    gone()
    @Dep("", level = DeprecationLevel.ERROR) class Local
    Local()
}

@Dep("", level = DeprecationLevel.ERROR) fun gone() {}

@Tgt(AnnotationTarget.CLASS) annotation class OnClass
@OnClass fun notAClass() {}

typealias Alias = kotlin.EqualityBound
// CASE: annotation targets
// NAMES:
@ConsistentCopyVisibility class NotData
@ExposedCopyVisibility object NotDataObject
@ConsistentCopyVisibility @ExposedCopyVisibility data class Both private constructor(val x: Int)

@Target(AnnotationTarget.PROPERTY) annotation class P
enum class E { @property:P Entry }

@JvmInline value class V(val x: Int) {
    @JvmName("other") fun simple() {}
    val p: Int @JvmName("getP2") get() = 1
}

class C {
    annotation class G<T>(val s: String)
    @G<Unresolved>("x") fun bar() = Unit
}

inline fun inlineArg(f: () -> Unit) = f()
inline fun crossArg(crossinline f: () -> Unit) = f()
val bad = @JvmSerializableLambda 1
val badRef = @JvmSerializableLambda ::inlineArg
fun lambdas() {
    inlineArg @JvmSerializableLambda { }
    crossArg(@JvmSerializableLambda fun() {})
}
// CASE: valid
// NAMES:
import kotlin.Deprecated as Dep
import kotlin.jvm.JvmName as JN

@JvmInline value class V(val x: Int) { fun f() {} }
@JN("ok") fun top(v: V) {}
@ConsistentCopyVisibility data class D private constructor(val x: Int)
@SinceKotlin("1.0") fun old() {}
@SinceKotlin(("1.0")) fun old2() {}
inline fun noInline(noinline f: () -> Unit) = f()
val s = @JvmSerializableLambda {}
fun use() { old(); old2(); noInline(@JvmSerializableLambda {}); dep() }
@Dep("x") fun dep() {}
annotation class G<T>(val s: String)
@G<String>("x") fun g() {}
enum class E { @field:Suppress("x") A }
// CASE: local annotation classes and companions
// NAMES:
// ONLY OURS: Main.kt:10:19: WRONG_MODIFIER_CONTAINING_DECLARATION
// ONLY OURS: Main.kt:9:19: WRONG_MODIFIER_CONTAINING_DECLARATION
// OTHER COLUMNS: Main.kt:10:19
fun f() {
    class L {
        annotation class A
    }
}
class C {
    companion object
    object O {
        companion object X
        companion object Y
    }
}
// CASE: a call after a return
// NAMES: -XXLanguage:+EagerLambdaAnalysis
fun test() {
    listOf(1, 2, 3).flatMap {
        if (it % 2 == 0) return@flatMap listOf(it)
        listOf()
    }
}
// CASE: a call before a return
// NAMES: -XXLanguage:+EagerLambdaAnalysis
fun test() {
    listOf(1, 2, 3).flatMap {
        if (it % 2 == 0) return@flatMap listOf()
        listOf(it)
    }
}
// CASE: returns that aren't allowed
// NAMES:
interface ClassData
fun f(): String {
    val o = object { init { if (true) return 0 } }
    fun g() { return@f }
    fun h() { return@f "" }
    return ""
}
fun g() = object : ClassData {
    init { if (true) return 0 }
}
fun <T> run(f: () -> T) = f()
fun h() = run {
    fun k() { return@h }
    1
}
fun n() = run {
    fun k() { return@n 1 }
    1
}
// CASE: recursive annotation arguments in local classes
// NAMES:
annotation class Anno(val number: Int)
fun local() {
    class L {
        @Anno(f(1))
        fun f(@Anno(f(2)) p: Int = 0) = 1
        @Anno(p)
        val p get() = 2
        @Anno(q)
        val q = 3
        val @receiver:Anno(4.r) Int.r get() = 4
    }
}
@Anno(g(1))
fun g(x: Int) = x
// CASE: single element for a named vararg
// NAMES:
annotation class Ann(vararg val s: String)
fun foo(vararg s: Int) {}
@Ann(s = "x")
fun test(i: IntArray) {
    foo(s = 1)
    foo(s = i)
}
// CASE: return to a label that isn't a function's here
// NAMES:
fun outer() {
    fun local() {
        return@outer
    }
    val o = object {
        fun m() { return@outer }
    }
    loop@ while (true) {
        listOf(1).forEach { return@loop }
    }
}
// CASE: several labels on a for loop, which kotlinc's backend fails on
// UNSUPPORTED: the JVM back end can't compile several labels on a for loop
fun f(xs: List<Int>) {
    l1@ l2@ for (x in xs) { if (x > 0) continue@l2 }
}
// CASE: several labels on a for loop with other errors
// NAMES:
fun f(xs: List<Int>) {
    l1@ l2@ for (x in xs) { if (x > 0) break@l1 }
}
// CASE: instance val in an annotation argument
// NAMES:
annotation class Anno(val s: String)
class C(val a: String) {
    val b = ""
    @Anno(b) constructor() : this("")
}
// CASE: mismatch of a @NoInfer type
// NAMES:
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <T> test1(t1: T, t2: @kotlin.internal.NoInfer T): T = t1
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <T> @kotlin.internal.NoInfer T.test2(t1: T): T = t1
class In<in T>
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <E> id(e: E): In<@kotlin.internal.NoInfer E> = TODO()
fun test5(x: In<String>) {}
fun interface Predicate<in T> { fun accept(i: T): Boolean }
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <T> sam(a: Predicate<@kotlin.internal.NoInfer T>, b: Predicate<T>): T = TODO()
fun usage(y: Int) {
    test1(1, "312")
    1.test2("")
    val x: In<String> = id(y)
    test5(id(y))
    sam({ x: String -> false }, { x: CharSequence -> true })
}
// CASE: each rule of a supertype list on its own
// NAMES:
open class C2
open class C3
interface T1
interface Test3 : C2, C3
enum class E : T1, C2(), Any()
class X : C2(), C2()
class Y : T1, T1()
annotation class KA
class Z : KA
class W : Any(), C2()
abstract class V : Z()
// CASE: HidesMembers on a member extension
// NAMES:
class A {
    fun forEach() = this
}
class B {
    @Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
    @kotlin.internal.HidesMembers
    fun A.forEach() = this@B
    fun test(a: A) {
        val x: A = a.forEach()
        with(a) { val y: A = forEach() }
    }
}
// CASE: annotations on a local variable's type parameters
// NAMES:
annotation class A1
annotation class A2(val some: Int = 12)
fun f() {
    val <@A1 @A2("x") T> local = 12
}
// CASE: arrays of annotation arguments that aren't constant
// NAMES:
@Repeatable
annotation class Ann(vararg val i: Int)
annotation class L(vararg val value: Long)
annotation class AnnAnn(vararg val a: Ann)
annotation class Arr(val a: Array<Ann>)
var i = 1
const val k = 1
fun nl(): Long = 1
val iAnn = Ann(1)
@Ann(*intArrayOf(i))
@Ann(*intArrayOf(k), *intArrayOf(i, k))
@Ann(*intArrayOf(k))
class T1
@L(value = [nl()])
@AnnAnn(*arrayOf(iAnn))
@Arr(arrayOf(iAnn))
class T2
@Arr([iAnn])
@AnnAnn(*[iAnn])
@Ann(*[i])
class T3
// CASE: annotations on a lambda's destructured entries
// NAMES:
@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class Ann
data class A(val x: Int, val y: String)
fun foo(block: (A) -> Unit) {}
fun bar() {
    foo { (a, @Ann b) -> }
}
// CASE: an outer class's property in a nested class's annotations
// NAMES:
@Target(AnnotationTarget.TYPE, AnnotationTarget.CLASS, AnnotationTarget.TYPE_PARAMETER)
annotation class Anno(val position: String)
open class A<T>
class Outer {
    val prop = 0
    @Anno("class $prop")
    class N<@Anno("tp $prop") T> : @Anno("st $prop") A<Int>()
    @Anno("inner $prop")
    inner class I
}
// CASE: annotation parameters' default values of another type that aren't constant
// NAMES:
// OTHER COLUMNS: Main.kt:4:35 Main.kt:6:44
fun skip() {}
fun s(): String = ""
annotation class A1(val e: Int = [{}])
annotation class A2(val e: Int = s())
annotation class A3(val e: Int = [1])
annotation class A4(val e: Array<String> = ::skip)
annotation class A5(val e: Array<String> = [::skip])
// CASE: arguments of library source annotations
// NAMES:
// ONLY OURS: Main.kt:1:9: ANNOTATION_ARGUMENT_MUST_BE_CONST
// OTHER COLUMNS: Main.kt:3:15
@Throws(Nope::class)
fun f() {}
@Suppress(x = 1)
fun g() {}
@Suppress(1)
fun h() {}
// CASE: annotation arguments passed twice
// NAMES:
// OTHER COLUMNS: Main.kt:2:11 Main.kt:4:15 Main.kt:6:24
annotation class B(val x: Int, val y: Int)
@B(1, x = 2, y = 3)
fun c() {}
@B(x = 1, x = 2, y = 3)
fun d() {}
@Suppress("a", names = ["b"])
fun e() {}
// CASE: a suppressed DSL scope violation
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
@DslMarker annotation class M
@M class Outer { fun a() {}; val p = 1 }
@M class Inner
fun outer(f: Outer.() -> Unit) = Outer().f()
fun inner(f: Inner.() -> Unit) = Inner().f()
fun before() { outer { inner { a(); p } } }
@Suppress("DSL_SCOPE_VIOLATION") fun hidden() { outer { inner { a(); p } } }
fun after() { outer { inner { a(); p } } }
class Members {
    @Suppress("DSL_SCOPE_VIOLATION") fun hidden() { outer { inner { a() } } }
    fun shown() { outer { inner { a() } } }
}
fun statements() {
    outer { inner { @Suppress("DSL_SCOPE_VIOLATION") a() } }
    @Suppress("DSL_SCOPE_VIOLATION") outer { inner { a() } }
    outer { inner { a() } }
}
// CASE: a suppressed DSL scope violation on a further line
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
@DslMarker annotation class M
@M class Outer { fun a() = 1 }
@M class Inner
fun outer(f: Outer.() -> Unit): Int { Outer().f(); return 1 }
fun inner(f: Inner.() -> Unit): Int { Inner().f(); return 1 }
operator fun Int.getValue(thisRef: Any?, property: Any?): Int = this
@Suppress("DSL_SCOPE_VIOLATION") val delegated by outer {
    inner { a() }
}
@Suppress("DSL_SCOPE_VIOLATION") val explicit: Any
    field = outer {
        inner { a() }
    }
@Suppress("DSL_SCOPE_VIOLATION") class Defaults(
    val x: Int = outer {
        inner { a() }
    }
)
class Primary @Suppress("DSL_SCOPE_VIOLATION") constructor(
    val x: Int = outer {
        inner { a() }
    }
)
class Secondary {
    @Suppress("DSL_SCOPE_VIOLATION") constructor(x: Int = outer {
        inner { a() }
    }, y: Int)
}
enum class Entries(x: Int) {
    @Suppress("DSL_SCOPE_VIOLATION") HIDDEN(outer {
        inner { a() }
    }),
    SHOWN(outer {
        inner { a() }
    })
}
val statement: Any
    field = outer {
        inner { @Suppress("DSL_SCOPE_VIOLATION") a() }
        inner { a() }
    }
val shown by outer {
    inner { a() }
}
// CASE: constants in Suppress
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
const val MISMATCH = "INITIALIZER_TYPE_MISMATCH"
const val NOTHING = "NOTHING"
@Suppress(MISMATCH) val hidden: Int = ""
@Suppress(NOTHING) val shown: Int = ""
object Constants {
    const val MISMATCH = "NOTHING"
    const val NOTHING = "INITIALIZER_TYPE_MISMATCH"
    @Suppress(MISMATCH) val shown: Int = ""
    @Suppress(NOTHING) val hidden: Int = ""
    class Nested {
        @Suppress(MISMATCH) val shown: Int = ""
        @Suppress(NOTHING) val hidden: Int = ""
    }
}
class Companions {
    @Suppress(MISMATCH) val shown: Int = ""
    @Suppress(NOTHING) val hidden: Int = ""
    companion object { const val MISMATCH = "NOTHING"; const val NOTHING = "INITIALIZER_TYPE_MISMATCH" }
}
class Shown {
    @Suppress(NOTHING) companion object {
        const val NOTHING = "INITIALIZER_TYPE_MISMATCH"
        val shown: Int = ""
    }
}
class Hidden {
    @Suppress(MISMATCH) companion object {
        const val MISMATCH = "NOTHING"
        val hidden: Int = ""
    }
}
// CASE: inherited constants in Suppress
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
const val DIAG = "INITIALIZER_TYPE_MISMATCH"
const val OTHER = "NOTHING"
open class Base { companion object { const val DIAG = "NOTHING"; const val OTHER = "INITIALIZER_TYPE_MISMATCH" } }
open class Middle : Base()
class Derived : Middle() {
    @Suppress(DIAG) val shown: Int = ""
    @Suppress(OTHER) val hidden: Int = ""
    class Nested { @Suppress(DIAG) val shown: Int = ""; @Suppress(OTHER) val hidden: Int = "" }
}
object Single : Base() { @Suppress(DIAG) val shown: Int = "" }
class Own : Base() {
    @Suppress(DIAG) val hidden: Int = ""
    companion object { const val DIAG = "INITIALIZER_TYPE_MISMATCH" }
}
@Suppress(DIAG) class OnClass : Base() { val hidden: Int = "" }
class Companion1 : Base() {
    @Suppress(DIAG) companion object {
        val shown: Int = ""
    }
}
interface Face { companion object { const val DIAG = "NOTHING" } }
class Implements : Face { @Suppress(DIAG) val hidden: Int = "" }
fun f() {
    class Local : Base() { @Suppress(DIAG) val shown: Int = "" }
    val o = object : Base() { @Suppress(DIAG) val shown: Int = "" }
}
// CASE: private constants in Suppress
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
const val DIAG = "INITIALIZER_TYPE_MISMATCH"
const val OTHER = "INITIALIZER_TYPE_MISMATCH"
open class Base {
    companion object { private const val DIAG = "NOTHING" }
    class Nested : Base() { @Suppress(DIAG) val shown: Int = "" }
}
class Derived : Base() { @Suppress(DIAG) val hidden: Int = "" }
open class Closed {
    private companion object { const val OTHER = "NOTHING" }
    class Nested : Closed() { @Suppress(OTHER) val shown: Int = "" }
}
class Below : Closed() { @Suppress(OTHER) val hidden: Int = "" }
open class Top { companion object { const val DIAG = "NOTHING" } }
open class Between : Top() { companion object { private const val DIAG = "INITIALIZER_TYPE_MISMATCH" } }
class Under : Between() { @Suppress(DIAG) val shown: Int = "" }
open class Guarded { companion object { protected const val DIAG = "NOTHING" } }
class Inheriting : Guarded() { @Suppress(DIAG) val shown: Int = "" }
// CASE: imported constants in Suppress
// NAMES:
package p
import p.Holder.DIAG
import p.Holder.OTHER as RENAMED
const val DIAG = "INITIALIZER_TYPE_MISMATCH"
const val RENAMED = "INITIALIZER_TYPE_MISMATCH"
object Holder { const val DIAG = "NOTHING"; const val OTHER = "NOTHING" }
@Suppress(DIAG) val a: Int = ""
@Suppress(RENAMED) val b: Int = ""
// CASE: Suppress of mismatches that would fail verification
// UNSUPPORTED: type mismatch: inferred type is String but Boolean was expected
// UNSUPPORTED: type mismatch: inferred type is String but Int was expected
@Suppress("CONDITION_TYPE_MISMATCH") fun f() { if ("") {} }
class A {
    @Suppress("FIELD_INITIALIZER_TYPE_MISMATCH") val x: Any
        field: Int = ""
}
// CASE: the name of another type mismatch in Suppress
// NAMES:
// OTHER COLUMNS: Main.kt:6:51
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
@Suppress("ARGUMENT_TYPE_MISMATCH") val a: Int = ""
@Suppress("INITIALIZER_TYPE_MISMATCH") fun f(n: Int): Int = f("")
@Suppress("RETURN_TYPE_MISMATCH") val b: Int = ""
@Suppress("TYPE_MISMATCH") val c: Int = ""
@Suppress("INITIALIZER_TYPE_MISMATCH") val d: Int = ""
@Suppress("INITIALIZER_TYPE_MISMATCH") val e: Int = null
@Suppress("TYPE_MISMATCH") fun g() { if ("") {} }
@Suppress("TYPE_MISMATCH", "NULL_FOR_NONNULL_TYPE") val h: String = null
@Suppress("NULL_FOR_NONNULL_TYPE") val i: String = null
// CASE: errors at
// NAMES:
annotation class A
abstract class B : A()
class C : B()
fun <T> f() = T::class
private val <T> List<T>.p get() = T::class
// CASE: actual typealias right sides
// NAMES: -Xmulti-platform
// OTHER COLUMNS: Main.kt:10:8 Main.kt:11:8 Main.kt:12:8 Main.kt:13:8 Main.kt:14:8 Main.kt:15:8 Main.kt:16:8 Main.kt:17:8 Main.kt:18:8 Main.kt:19:8 Main.kt:20:8 Main.kt:21:8 Main.kt:6:8 Main.kt:7:8 Main.kt:8:8 Main.kt:9:8
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class A<T : A<T>>
class B<T>
typealias MyNothing = Nothing
typealias Tmp<K> = MutableList<K>
typealias MyNullable = String?
actual typealias C1 = String
actual typealias C2<A> = List<String>
actual typealias C4<D, E> = MutableMap<D, E>
actual typealias C5<F, G> = MutableMap<G, F>
actual typealias C51 = MutableMap<String, String>
actual typealias C53<T> = A<A<T>>
actual typealias C6<H> = MutableList<H>
actual typealias C7<I> = MutableList<out I>
actual typealias C8<J> = MutableList<*>
actual typealias C10<L> = Tmp<L>
actual typealias E01 = Nothing
actual typealias E02 = MyNothing
actual typealias E03 = String?
actual typealias E04 = MyNullable
actual typealias E06 = Deprecated
actual typealias E07 = Synchronized
// CASE: actual typealias of the type that isn't an error
// UNSUPPORTED: 'actual typealias' cannot expand to 'NonError'
// UNSUPPORTED: has no corresponding 'expect' declaration
// kotlinc doesn't let the command line turn this feature on.
// OPTIONS: -XXLanguage:+RichErrors -Xmulti-platform
actual typealias E05 = NonError
// CASE: local classes with one name
// NAMES:
class K {
    init { class B }
    init { class B }
    fun f(i: Int) { class C }
    fun f(i: String) { class C }
    fun g() { run { class D }; class D }
}
