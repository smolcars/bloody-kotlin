// CASE: an is check of a bare type that is an error
// NAMES:
interface Left<T> { val z: String }
fun f(a: Any) {
    if (a is Left) a.z
    when (a) { is Left -> a.z }
}
// CASE: joins with unresolved sides
// NAMES:
// ONLY JETBRAINS: Main.kt:8:58: RETURN_TYPE_MISMATCH
// OTHER COLUMNS: Main.kt:6:1
fun a(b: Boolean): String? = if (b) arrayOf(1) else XYZ
fun c(s: String): String? = when (s) { "a" -> XYZ; "b" -> 1; else -> ABC }
fun d(): String? = try { 1 } catch (e: Exception) { XYZ }
fun e(n: Int?): String? = n ?: XYZ
fun f(): String = XYZ ?: 1
fun g(b: Boolean) = if (b) throw Exception() else XYZ
fun h(s: String) = when (s) { "a" -> XYZ; else -> ABC }
fun i(): Int? { val w = XYZ.value ?: return null; return w.get() }
// CASE: object, class or package where a variable or value is expected
// NAMES:
// OTHER COLUMNS: Main.kt:4:9 Main.kt:5:9 Main.kt:6:14
object O
class K
fun f() {
    O = 1
    K = 2
    kotlin = 3
    O++
    val x = kotlin
    val y = kotlin.collections
}
// CASE: smart cast of a var that a closure declared before the check assigns
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo() {
    var s: String? = ""
    fun closure() { s = null }
    if (s != null) {
        closure()
        s.length
    }
}
// CASE: member val assigned through another receiver that is this
// NAMES:
class A {
    val x: Int
    var v: Int
    init {
        with(this) { x = 1 }
        apply { v = 2 }
        fun A.g() { x = 3 }
        val h: A.() -> Unit = { x = 4 }
    }
}
// CASE: compound assignment on a smart cast a closure makes unstable
// NAMES:
// ONLY OURS: Main.kt:14:11: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:14:9: SMARTCAST_IMPOSSIBLE
fun runWithoutContract(block: () -> Unit): Unit = block()
fun <R> materialize(): R = null!!
fun test3() {
    var x: Any? = materialize()
    require(x is String)
    runWithoutContract {
        x += ""
    }
}
fun test36() {
    var y: Any? = materialize()
    runWithoutContract {
        require(y is String)
        y += ""
    }
}
// CASE: smart casts that lambdas which may run later end
// NAMES:
// OTHER COLUMNS: Main.kt:7:11
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo(x: Int, y: Any?, z: Int) {}
fun trans(n: Int, f: () -> Boolean) = if (f()) n else null
fun test1() {
    var x: String? = null
    if (x != null) {
        foo(x.length, run { x = "" }, x.length)
        x.length
    }
}
fun test2() {
    var s: String? = ""
    if (s != null) {
        val block: () -> Unit
        run { block = { s = null } }
        block()
        s.length
    }
}
fun test3() {
    var i: Int? = 5
    if (i != null) {
        fun can(): Boolean { i = null; return true }
        trans(i, ::can)
    }
}
// CASE: a redeclared local is the later one
// NAMES:
// OTHER COLUMNS: Main.kt:5:5 Main.kt:6:5
data class A(val x: Int, val y: String)
fun takeInt(i: Int) {}
fun foo(block: (A) -> Unit) {}
fun bar() {
    val a = 1
    val a = ""
    takeInt(a)
    foo { [b, b] -> takeInt(b) }
}
// CASE: annotated when subject variable
// NAMES:
// OTHER COLUMNS: Main.kt:4:11
fun foo() = 1
fun test() {
    when (@Suppress("x") val x = foo()) { 1 -> x }
    when (@Unresolved val y = foo()) { 1 -> y }
}
// CASE: when condition that suggests a guard
// NAMES:
// OTHER COLUMNS: Main.kt:3:14
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f(x: String, y: Boolean, b: Boolean) {
    when (x) {
        "OK" && b -> 1
        else -> 2
    }
    when (y) {
        true && b -> 1
        else -> 2
    }
}
// CASE: overload only an unstable smart cast has
// NAMES:
interface A { fun baz(x: Any) {} }
interface B { fun baz(x: Int, y: Int) {} }
var x: A = null!!
fun t() {
    if (x is B) {
        x.baz("")
        x.baz(1, 2)
    }
}
// CASE: smart cast in a lambda of a var assigned after it
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class Stable(val x: String? = "")
fun invokeLater(body: () -> Unit) {}
fun f() {
    var s: String? = ""
    var b = Stable()
    invokeLater {
        s as String
        s.length
        b.x as String
        b.x.length
    }
    s = null
    b = Stable()
}
// CASE: += whose plusAssign is ambiguous through an error argument
// NAMES: -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
// OTHER COLUMNS: Main.kt:4:5 Main.kt:6:5 Main.kt:7:5 Main.kt:8:5 Main.kt:9:5
enum class Something { A, B }
fun test() {
    val l = mutableListOf<Set<Something>>()
    l += setOf(A)
    var m = mutableListOf<Set<Something>>()
    m += setOf(A)
    l += setOf(undefined)
    l += emptySet()
    l += setOf()
    val n = mutableListOf<Something>()
    n += listOf(A)
}
// CASE: argument
// NAMES:
class Box(var item: String?)
fun expectString(it: String) {}
fun myRun(block: () -> Unit) {}
fun Box.test(b: Box) {
    val other = Box("")
    myRun {
        if (item != null) {
            expectString(item)
            other.item = null
            expectString(item)
            this.item = null
            expectString(item)
        }
    }
    if (b.item != null) expectString(b.item)
    b.item = "xyz"
    expectString(b.item)
}
// CASE: return and receiver
// NAMES:
// ONLY JETBRAINS: Main.kt:10:46: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:11:26: warning: RETURN_VALUE_NOT_USED
class Mutable(var y: String?) {
    fun foo(): String {
        if (y != null) return y
        return ""
    }
}
data class Data(val x: Int?)
class C(var x: Int?)
fun test(pair: Pair<String?, Data>, b: C) {
    if (pair.second.x != null) pair.second.x.inc()
    if (b.x != null) b.x.inc()
}
// CASE: operators
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class C(var n: Int?)
fun test(c: C) {
    if (c.n != null) c.n * 2
    if (c.n != null) c.n < 2
}
// CASE: implicit invoke
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class KlassA(arg: (() -> Unit)?) {
    var func: (() -> Unit)? = arg
    init {
        if (func != null) {
            func()
        }
        func = {}
        func()
    }
}
interface SomeInterface {
    val interfaceMethod: (() -> Int)?
}
fun someFun(someInterface: SomeInterface) {
    if (someInterface.interfaceMethod != null) {
        someInterface.interfaceMethod()
    }
}
// CASE: assigned entry when
// NAMES:
enum class MyEnum { A, B, C }
sealed interface S { object A : S; object B : S; object C : S }
fun w1(i: MyEnum): Int {
    var x: MyEnum = i
    x = MyEnum.B
    return when (x) {
        MyEnum.B -> 2
    }
}
fun w2(i: MyEnum): Int {
    var x: MyEnum = i
    x = MyEnum.B
    return when (x) {
        MyEnum.A -> 2
        MyEnum.C -> 2
    }
}
fun w3(i: MyEnum): Int {
    val x: MyEnum = MyEnum.B
    return when (x) {
        MyEnum.B -> 2
    }
}
fun w4(i: S): Int {
    var x: S = i
    x = S.B
    return when (x) {
        S.B -> 2
    }
}
fun w5(i: MyEnum, b: Boolean): Int {
    var x: MyEnum = i
    if (b) x = MyEnum.B else x = MyEnum.C
    return when (x) {
        MyEnum.B -> 2
        MyEnum.C -> 2
    }
}
fun w6(i: MyEnum): Int {
    var x = MyEnum.B
    return when (x) {
        MyEnum.B -> 2
    }
}
fun u1(c: Boolean): Int {
    var b = c
    b = true
    return when (b) { true -> 1 }
}
fun u2(): Int {
    val x = MyEnum.B
    return when (x) { MyEnum.B -> 2 }
}
fun u3(): Int {
    var x: MyEnum = MyEnum.B
    return when (x) { MyEnum.B -> 2 }
}
fun u4(i: MyEnum): Int {
    var x = i
    x = MyEnum.B
    val y = x
    return when (y) { MyEnum.B -> 2 }
}
fun u5(i: MyEnum): Int {
    var x = i
    x = MyEnum.B
    x = i
    return when (x) { MyEnum.B -> 2 }
}
fun u6(i: MyEnum?): Int {
    var x = i
    x = MyEnum.B
    return when (x) { MyEnum.B -> 2 }
}
fun u7(i: MyEnum): Int {
    var x = i
    x = MyEnum.B
    run { }
    return when (x) { MyEnum.B -> 2 }
}
fun u8(x: MyEnum): Int {
    if (x == MyEnum.A) return 1
    val y = x
    return when (y) { MyEnum.B -> 2; MyEnum.C -> 3 }
}
// CASE: smart-cast property of function type invoked
// NAMES:
class A(val x: (String.() -> Unit)?, val y: ((String) -> Int)?, val z: (() -> Unit)?)
fun test(a: A) {
    if (a.x != null) a.x("")
    if (a.y != null) a.y("")
    if (a.z != null) a.z()
    a.z()
}
// CASE: or with a right side that ends false
// NAMES:
fun t1(foo: Any?) {
    foo == null || foo !is String && throw Exception()
    val k: String? = foo
}
fun t2(foo: Any?) {
    foo == null || foo !is String? && throw Exception()
    val k: String? = foo
}
fun t3(foo: Any?) {
    foo is String && foo.length > 0 || return
    val k: String = foo
}
// CASE: literal false still smart-casts
// NAMES:
interface A { fun foo() }
fun t(x: Any) {
    if (x is A && false) x.foo()
    if (false && x is A) x.foo()
}
// CASE: smart cast in the arguments after a lambda argument that assigns the var
// NAMES:
fun foo(x: Int, y: Any?, z: Int) {}
fun bar(x: Int, y: Any?, z: Int) {}
fun bar(x: Int, y: Any?, z: Long) {}
fun <T> gen(x: Int, y: Any?, z: T) {}
fun t1(x0: String?) { var x = x0; if (x != null) foo(x.length, { x = null }, x.length) }
fun t2(x0: String?) { var x = x0; if (x != null) bar(x.length, { x = null }, x.length) }
fun t3(x0: String?) { var x = x0; if (x != null) gen(x.length, { x = null }, x.length) }
fun t4(x0: String?) { var x = x0; if (x != null) foo(x.length, run { x = null }, x.length) }
// CASE: is check of a projected subject's subclass
// NAMES:
sealed class SG<T> {
    class O1<T>(val p1: Int) : SG<T>()
    class O2<T>(val p2: Int) : SG<T>()
}
open class Base<T>
class Sub<T> : Base<T>()
class Pair2<A, B> : Base<A>()
class Fixed : Base<String>()
interface Src<out T>
class SrcImpl<T> : Src<T>
fun t(i2: SG<out CharSequence>, i3: SG<in String>, b: Base<out Number>, s: Src<Number>, s2: Src<out Number>) {
    if (i2 is SG.O2<CharSequence>) println(i2.p2)
    if (i2 is SG.O2<in CharSequence>) println(i2.p2)
    if (i2 is SG.O2<out CharSequence>) println(i2.p2)
    if (i2 is SG.O2<String>) println(i2.p2)
    if (i3 is SG.O1<String>) println(i3.p1)
    if (i3 is SG.O1<Any>) println(i3.p1)
    if (b is Sub<Number>) println(b)
    if (b is Sub<Int>) println(b)
    if (b is Pair2<Number, String>) println(b)
    if (s is SrcImpl<Number>) println(s)
    if (s is SrcImpl<Int>) println(s)
    if (s2 is SrcImpl<Number>) println(s2)
}
// CASE: is check of a projected subject's own class
// NAMES:
open class Base<T>
class Sub<T> : Base<T>()
fun f(list: MutableList<out Any?>, b: Base<out Number>, a: Any, c: Collection<out Number>) {
    if (list is ArrayList<Any?>) println(1)
    if (list is MutableList<Any?>) println(2)
    if (b is Base<Number>) println(3)
    if (b is Sub<Number>) println(4)
    if (a is Base<out Number>) { if (a is Sub<Number>) println(5) }
    if (c is MutableList<Number>) println(6)
    if (c is ArrayList<Number>) println(7)
}
// CASE: branches inferred Nothing
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun <K> id(it: K) = it
fun <K> id2(it: K, f: () -> Unit) = it
fun <E> sc2(arg: E?): E = TODO()
fun fail(): Nothing = TODO()
fun t1(s: String?) {
    id(if (s != null) "" else fail())
    s.length
}
fun t2(s0: String?) {
    var s = s0
    id2(if (s != null) "" else fail()) { s = null }
    s.length
}
fun t3(s: String?) {
    if (s == null) sc2(null)
    s.length
}
// CASE: when branch of type Nothing? covers null
// NAMES:
enum class E { A, B }
fun nullableNothing(): Nothing? = null
fun withNullableNothing(e: E?) = when (e) {
    E.A -> 5
    E.B -> 6
    nullableNothing() -> null
}
fun withWrongNullableNothingCheck(e: E?) = when (e) {
    E.A -> 3
    E.B -> 4
    !is Nothing? -> null
}
// CASE: variance beside an argument that is an error
// NAMES:
// OTHER COLUMNS: Main.kt:3:14 Main.kt:4:14
class Inv<T>
interface Test<in I, out O> {
    fun f(i: Pair<O, Inv>)
    fun g(i: Pair<O, Unresolved>)
    fun h(i: Pair<I, Inv>)
}
// CASE: a reified T's T & Any is erased; a val of this smart cast to a final class's type is stable
// NAMES:
// OTHER COLUMNS: Main.kt:11:22
import kotlin.contracts.*
@OptIn(ExperimentalContracts::class)
inline fun <reified T> isT(t: T, other: Any): Boolean {
    contract { returns(true) implies (other is T) }
    return other is T
}
abstract class CV<out T>(open val value: T)
open class C(v: Any) : CV<Any>(v) {
    class F : C(Any())
    inline fun <reified T : F?> dnn() {
        if (this is (T & Any)) { if (value is String) println(value.length) }
    }
    inline fun <reified T : F?> param() {
        if (this is T) { if (value is String) println(value.length) }
    }
    fun intersection(s: String) {
        if (!isT(s, this)) return
        if (value is String) println(value.length)
    }
    fun open() {
        if (value is String) println(value.length)
        if (this !is CharSequence) return
        if (value is String) println(value.length)
    }
}
// CASE: an initializer's type mismatch is at the =, but for a name or a call
// NAMES:
class B
val p: B =
    if (true) B() else ""
fun f(flag: Boolean) {
    val a: B =
        when { flag -> B(); else -> "" }
    val b: B =
        try { "" } finally {}
    val c: Int =
        { 1 }
    val d: B =
        ""
}
// CASE: when assertion flow
// NAMES:
// OTHER COLUMNS: Main.kt:14:15 Main.kt:9:15
fun match(s: String) = s.isEmpty()
fun route(s: String?) = when {
    match(s!!) -> s.length
    s.startsWith("a") -> s.length
    else -> s.length
}
fun conditional(s: String?, b: Boolean) = when {
    b && match(s!!) -> 1
    else -> s.length
}
class Probe { fun test(x: String) = false }
fun guarded(p: Probe?, s: String?) = when {
    p?.test(s!!) == true -> 1
    else -> s.length
}
// CASE: when exit overlap
// NAMES:
sealed interface Root
open class First: Root
class Child : First()
class Second: Root
fun unsafe(x: Root): Int {
    when(x) {
        is Child -> Unit
        is First -> return 1
        is Second -> Unit
    }
    return when(x) { is Second -> 2 }
}
