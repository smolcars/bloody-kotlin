// CASE: function assign target
// NAMES:
// OTHER COLUMNS: Main.kt:4:7 Main.kt:6:7
class C { fun f() {}; fun g(i: Int) = i }
fun h(s: String?, t: String, c: C?, d: C) {
    t.trim = 1
    c.f = 1
    d.g = 1
    s.length = 2
    t.length = 2
    t.hashCode = 3
}
// CASE: compound assignment of an element that set doesn't take
// NAMES:
// OTHER COLUMNS: Main.kt:17:13
object M {
    operator fun get(i: Int) = 0
    operator fun set(i: Int, newValue: String) {}
}
object N {
    operator fun get(i: Int) = 0
    operator fun set(i: Int, newValue: Int) {}
}
object Q {
    operator fun get(i: Int) = 0
    operator fun set(i: Int, j: Int, newValue: Int) {}
}
class P
operator fun P?.plus(n: Int): P? = this
fun t(a: Array<P>, l: MutableList<P>) {
    M[0] += 1
    N[0] += "s"
    M[0] -= 1
    Q[0] *= 1
    a[0] += 1
    l[0] += 1
    ++M[0]
    N[0] += 1
}
// CASE: increment of a builder's variable
// NAMES:
interface Foo<T : Any> {
    var a: T
}
fun <T : Any> myBuilder(block: Foo<T>.() -> Unit): Foo<T> = null!!
fun main() {
    myBuilder {
        a = 45
        a++
    }
}
// CASE: setter projected out
// NAMES:
class Y<T>(var t: T)
var <T> Y<T>.proxyT: T
    get() = t
    set(value) { t = value }
fun test(y: Y<out Number>) {
    y.t = 5
    y.proxyT = 5
}
// CASE: invoke of overloads that aren't operators
// NAMES:
// OTHER COLUMNS: Main.kt:4:6
fun Int.invoke(i: Int, a: Any) {}
fun Int.invoke(a: Any, i: Int) {}
fun foo(i: Int) {
    i(1, 1)
}
// CASE: component functions that don't resolve
// NAMES:
// OTHER COLUMNS: Main.kt:11:27 Main.kt:12:16
class MyClass
class SomeClass
class X
class MyClass2
operator fun SomeClass.component1() {}
operator fun SomeClass.component2() {}
operator fun <T> X.component1(): T = TODO()
fun MyClass2.component1() = 1.2
fun MyClass2.component1() = 1.3
fun test(mc2: MyClass2) {
    val (o3, o4) = MyClass()
    val (y) = X()
    val (c) = mc2
}
// CASE: lambdas and anonymous functions that don't fit their expected types
// NAMES:
// OTHER COLUMNS: Main.kt:13:9 Main.kt:8:21
fun produceSuspend(f: () -> suspend () -> Unit) {}
fun produce(): suspend () -> Unit = fun () {}
fun foo1(f: (Int) -> String) {}
var f14: Function<Int> = { "" }
var v: (Int) -> Unit = {}
val a0: () -> Int = fun(): String = "1"
val a1: () -> Int = fun(): String { return "1" }
val f6: () -> Int = { it: Any -> "" }
fun r1(): (Int) -> Unit = { -> }
fun t() {
    produceSuspend { fun() {} }
    f14 = { "" }
    v = { -> }
    foo1 { x, y -> 42 }
    foo1(fun(): String = "1")
}
// CASE: unsafe calls of numbers' operators
// NAMES:
// ONLY JETBRAINS: Main.kt:2:5: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:3:5: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:2:17 Main.kt:3:17 Main.kt:6:20
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun t(x: Int?, s: String, b: Byte?) {
    with(s) { x.inc() }
    with(s) { x.plus(1) }
    with(s) { x + 1 }
    with(s) { -x }
    val i: Int = x.dec()
    val j: Int = -b
}
// CASE: nullable value invoked
// NAMES:
// OTHER COLUMNS: Main.kt:9:8
class O { operator fun invoke() {} }
class Cls { fun m() { q() } }
val Cls.p: O get() = O()
val Cls.q: O? get() = null
operator fun String.invoke(i: Int) {}
fun f(a: Cls?, b: Cls, s: String?) {
    a?.p()
    b.q()
    b?.q()
    a.p()
    s(1)
}
// CASE: member val assigned through a lambda's receiver
// NAMES:
class A {
    val x: Int
    init {
        run { x = 1 }
    }
    fun f() {
        val y: Int
        run { y = 2 }
    }
}
// CASE: member val assigned through the class's this in a lambda
// NAMES:
class A {
    val x: Int
    val y: Int
    val z: Int
    init {
        run { println(z) }
        kotlin.run { x = 1 }
        run { this@A.y = 2 }
        also { z = 3 }
    }
}
// CASE: operators of types without them, and calls on nullable receivers
// NAMES:
// OTHER COLUMNS: Main.kt:12:7
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class A {
    fun f(x: Boolean): Int = 0
    fun f(y: String): Int = 0
    fun g(x: Boolean): Int = 0
}
operator fun A.unaryMinus() {}
class B
operator fun B.unaryMinus() {}
operator fun B.plus(b: B) {}
fun test(a: A?, b: B?, n: Int?, s: String?, c: Char, k: Boolean?) {
    a.f()
    a.g(1)
    -false
    b + 1
    true + 1
    !"x"
    !s
    -s
    !k
    1 + n
    1 < n
    1 < "x"
    "x" < 1
    'a' + 'b'
    -c
    c * 2
}
// CASE: private operator conventions in a public inline function
// NAMES:
// ONLY OURS: Main.kt:17:16: NON_PUBLIC_CALL_FROM_PUBLIC_INLINE
// ONLY OURS: Main.kt:17:16: NON_PUBLIC_CALL_FROM_PUBLIC_INLINE
// OTHER COLUMNS: Main.kt:22:19
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
import kotlin.reflect.KProperty
private operator fun String.getValue(t: Any?, p: KProperty<*>) = "OK"
object O
private operator fun O.compareTo(other: O) = 1
private operator fun O.contains(other: O) = true
private operator fun O.iterator() = O
private operator fun O.next() = O
private operator fun O.hasNext() = false
private operator fun O.get(i: Int) = O
private operator fun O.not() = O
private operator fun O.plus(other: O) = O
private operator fun O.rangeTo(other: O) = O
inline fun foo(o: O) {
    val x by ""
    o < o
    o in o
    for (o1 in o) {}
    o[1]
    !o
    o + o
    o..o
    when (o) { in o -> {} else -> {} }
}
// CASE: operator names of nested objects with invoke
// NAMES:
object A {
    object plus { operator fun invoke(x: Int): A = A }
    object plusAssign { operator fun invoke(x: Int): A = A }
    object not { operator fun invoke(): A = A }
    object contains { operator fun invoke(x: Int): A = A }
    object compareTo { operator fun invoke(x: Int): A = A }
    object rangeTo { operator fun invoke(x: Int): A = A }
}
val p = A + 1
fun pa() { A += 1 }
val n = !A
val c = 1 in A
val ct = A > 2
val r = A .. 3
// CASE: destructuring a nullable value
// NAMES:
data class D(val x: Int, val y: Int)
class E
operator fun E.component1() = 1
fun f(d: D?, e: E?, l: List<D?>) {
    val (a, b) = d
    val (c) = e
    for ((g, h) in l) {}
}
// CASE: an ambiguous componentN
// NAMES:
// OTHER COLUMNS: Main.kt:8:21
class A {
    operator fun component1() = 1
    operator fun component1() = 1
    operator fun component2() = 1
}
class C { operator fun iterator(): Iterator<A> = null!! }
fun test() {
    for ((x, y) in C()) {}
}
// CASE: inc and dec that return another type, and of constants
// NAMES:
// OTHER COLUMNS: Main.kt:11:17 Main.kt:2:14 Main.kt:3:14
class WrongIncDec() {
    operator fun inc(): Int = 1
    operator fun dec(): Int = 1
}
fun test() {
    var x = WrongIncDec()
    x++
    --x
}
const val a = 1
const val i1 = 1++
const val i2 = --1
// CASE: var after a mismatched assignment
// NAMES:
// OTHER COLUMNS: Main.kt:8:7
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f() {
    var x: Int? = 1
    x = "a"
    x.length
    x.inc()
    x..2
    x in 1..2
    x === "1"
}
// CASE: += on a var known to be null
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f() {
    var x: Int? = 1
    x = null
    x += 1
    x..2
}
// CASE: for loop names
// NAMES:
// OTHER COLUMNS: Main.kt:12:5
class MyList { operator fun iterator(): MyIterator = TODO() }
interface One
interface Two
class MyIterator : One, Two
operator fun One.hasNext(): Boolean = TODO()
operator fun Two.hasNext(): Boolean = TODO()
operator fun Any.next(): Any = TODO()
open class Base
class Derived : Base()
fun test(list: MyList, bases: Array<Base>) {
    for (x in list) {}
    for (d: Derived in bases) {}
}
// CASE: compound assignment through an out projection
// NAMES:
interface Tr<T> { var v: T }
fun t1(t: Tr<out String>) { t.v += null!! }
fun t2(t: Tr<out Int>) { t.v -= 1L }
fun t3(t: Tr<out Any>) { t.v += 1 }
fun t4(t: Tr<out Int>) { t.v++ }
fun t5(t: Tr<out Int?>) { t.v++ }
// CASE: operator on two nullable values
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f(i: Long?, j: Long?) {
    var k: Long? = j
    i + i
    k++ + j
    ++k + j
}
// CASE: for loop calls with no applicable candidate
// NAMES:
interface I1
interface I2
class C : I1, I2
fun I1.iterator() = C()
fun I2.iterator() = C()
fun I1.hasNext() = true
fun I2.hasNext() = true
fun I1.next() = 1
fun I2.next() = 1
class Coll { operator fun iterator() = C() }
fun t(c: C, d: Coll) {
    for (x in c) {}
    for (x in d) {}
}
// CASE: local and recursive inline functions
// NAMES:
// OTHER COLUMNS: Main.kt:2:12
inline fun topLevelInlineFun() {
    inline fun localInlineFun() {}
    localInlineFun()
}
inline operator fun <T, V> Function1<T, V>.inc() : Function1<T, V> {
    return this++
}
// CASE: operator member with a lambda argument
// NAMES:
fun t() {
    val a = {1} in setOf({1f})
    val m = mutableListOf<(Int) -> String>()
    val b = { x: String -> "" } in m
}
// CASE: for loop iterator operators
// NAMES:
// OTHER COLUMNS: Main.kt:12:17 Main.kt:13:17 Main.kt:14:17 Main.kt:15:16
class It { operator fun hasNext() = false; operator fun next() = 1 }
class C1 { operator fun iterator(): It? = null }
class It2 { operator fun hasNext() = false }
class C2 { operator fun iterator(): It2 = It2() }
class It3
class C3 { operator fun iterator(): It3 = It3() }
interface Doo
operator fun Doo.next() {}
class X
operator fun <T> X.iterator(): Iterable<T> = TODO()
fun f() {
    for (x in C1()) {}
    for (x in C2()) {}
    for (x in C3()) {}
    for (x in X()) {}
}
// CASE: captured member val initialization
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class Test {
    val h: String
    val i: String
    init {
        object {
            init { h = "x" }
            fun f() { h = "z" }
        }
        class Local {
            init { i = "y" }
        }
    }
}
// CASE: upper bound violated in a type operator or a parameter bound
// NAMES:
interface Consumer<T : Consumer<T>>
class Impl : Consumer<Impl>
fun main() { val e = Impl() as Consumer<Any> }
interface MyI
fun <T : Enum<out MyI>> f(arg: T) {}
class C<T : Enum<out MyI>>(val arg: T)
// CASE: uninferred value set through a star projection
// NAMES:
// OTHER COLUMNS: Main.kt:5:18 Main.kt:5:7
class Inv<T>
fun <T> invOf(): Inv<T> = Inv()
abstract class Base<T> { var foo: Inv<T>? = null }
fun test(x: Base<*>) {
    x.foo = invOf()
    x.foo = null
}
// CASE: values assigned to expressions that aren't variables
// NAMES:
// OTHER COLUMNS: Main.kt:3:8 Main.kt:4:19 Main.kt:5:9
fun foo(): Int = 1
fun test() {
    foo() = 1
    foo().toString() = 1
    run {
        print("")
    } = 1
}
// CASE: nullable operator extensions
// NAMES:
operator fun <T> MutableList<T>?.set(t: Int, w: Any?) {}
operator fun <T> List<T>?.get(t: Int): T? = this?.get(t)
operator fun Int?.inc(): Int = 1
operator fun (() -> Unit)?.invoke() {}

fun f(l: MutableList<Int>?, q: (() -> Unit)?, ll: MutableList<MutableList<Int>>?, r: (() -> Int)?) {
    l[0]++
    q()
    ll[0][0]++
    r()
}
// CASE: assign class ext prop in lambda
// NAMES:
val Some.z: String get() = "ok"
var Some.w: String get() = "ok"; set(v) {}
class Some {
    val b: String = 123.run {
        z = "error"
        w = "fine"
        val q: String = z
        "there"
    }
    fun f() { with(1) { z = "e"; w = "x" } }
}
// CASE: extension invoke of a built-in type
// NAMES:
fun foo(): Int = 0
object Explicit {
    operator fun Any.invoke(): String = "Fail"
    val foo: String = foo()
}
object E2 {
    operator fun Any.invoke(): String = "Fail"
    val foo: Int = 1
    fun t(): String = foo()
}
object O {
    operator fun Any.invoke(): String = "Fail"
    val a: Int = a + 1
    val f: () -> String = f()
}
// CASE: operator on a recursive local call
// NAMES:
// OTHER COLUMNS: Main.kt:2:43
fun f() {
    fun fact(n: Int) = { if (n > 0) { fact(n - 1) * n } else 1 }
}
// CASE: operator returning an unresolved type
// NAMES:
// OTHER COLUMNS: Main.kt:2:14 Main.kt:3:14
interface E {
    operator fun compareTo(other: Any): Unknown
    operator fun contains(other: Any): Unknown
}
// CASE: increment of a literal
// NAMES:
fun f() {
    ++"a"
}
