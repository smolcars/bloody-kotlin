// CASE: lambda value param mismatch
// NAMES:
// OTHER COLUMNS: Main.kt:6:14
class Box<T> {
    var prop: (T, Int) -> Unit = { _, _ -> }
    fun get(lam: (T, Int) -> Unit) {}
}
fun f(b: Box<Int>) {
    b.prop = { x: Int, y: String -> }
    b.get { x: Int, y: String -> }
}
fun r1(): (Int, Int) -> Unit = { x: Int, y: String -> }
// CASE: builder local lambda it
// NAMES:
// ONLY OURS: Main.kt:1:12: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:2:12: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:3:22: CANNOT_INFER_IT_PARAMETER_TYPE
// OTHER COLUMNS: Main.kt:1:22 Main.kt:1:41 Main.kt:2:22 Main.kt:2:38 Main.kt:3:33
fun a1() { buildList { val foo = { first() }; add(0, foo) } }
fun a5() { buildList { add(0, { first() }) } }
fun a6() { val foo = { emptyList() } }
// CASE: candidate taking a named argument twice
// NAMES:
fun overloaded(vararg args: Int, func: () -> Unit) {}
fun overloaded(args: Iterable<Int>, func: () -> Unit) {}
fun foo() {
    overloaded("a", "b", func = {})
    overloaded("a", "b", func = unresolvedX)
    overloaded("a", "b", func = 1)
    overloaded("a", "b") {}
    overloaded(1, 2, func = {})
}
// CASE: lambda result against an explicit type argument's parameter
// NAMES:
fun <T> run2(value: () -> T): T = value()
fun <T> consume(t: T) {}
fun takeInt(i: Int) {}
fun t() {
    consume<Int>(run2 { "" })
    takeInt(run2 { "" })
    val x: Int = run2 { "" }
}
// CASE: function literals that don't fit their function type
// NAMES:
fun bar(f: (Int, Int) -> Int) {}
fun foo(f: String.() -> Int) {}
fun test() {
    bar { it + 1 }
    foo(fun () = length)
}
// CASE: a lambda passed for a type parameter
// NAMES:
// OTHER COLUMNS: Main.kt:3:8 Main.kt:4:8 Main.kt:5:8 Main.kt:6:8 Main.kt:7:7
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun <T> id(t: T): T = t
fun test() {
    id { undefined() }
    id { undefinedName }
    id { 1; undefined() }
    id { x: Int -> undefined() }
    id(fun() = undefined())
}
// CASE: an anonymous function for a type parameter
// NAMES:
fun test() {
    val a: Array<() -> Int> = arrayOf(fun() {})
    val b: Array<() -> Int> = arrayOf(fun(): String = "")
    val c: Array<() -> Int> = arrayOf(fun() { return 42 })
    val d: Array<() -> Unit> = arrayOf(fun() {})
    val e: Array<() -> Any> = arrayOf(fun() {})
    val f: Array<() -> Int> = arrayOf(fun() = 42)
}
// CASE: CL ambiguous before lambda
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER COLUMNS: Main.kt:7:8
fun <T : Set<*>, R> dubRun(x: T, y: T, b: (T) -> R): R = TODO()
fun foo(x: Int) {}
fun foo(x: String) {}
fun bar(x: Int) {}
fun main() {
    dubRun([1, 2, 3], mutableSetOf(4, 5, 6)) { 42 }
    foo(dubRun([1, 2, 3], mutableSetOf(4, 5, 6)) { 42 })
    bar(dubRun([1, 2, 3], mutableSetOf(4, 5, 6)) { 42 })
    bar(dubRun([1, 2, 3], setOf(4, 5, 6)) { 42 })
}
// CASE: CL sam lambda element
// NAMES: -XXLanguage:+CollectionLiterals
fun interface MyGenericSam<T> {
    fun foo(): T?
    companion object {
        operator fun <T> of(vararg subtasks: MyGenericSam<T>): MyGenericSam<T> = MyGenericSam { null }
    }
}
fun <K> takeGenericSam(sam: MyGenericSam<K>) { }
fun test() {
    takeGenericSam<Int>([{ 42L }])
    val x: MyGenericSam<Int> = [{ 42L }]
    takeGenericSam<Int>([{ 42 }, { 42L }])
    takeGenericSam<Int>([{ 42 }, MyGenericSam<String> { "" }])
    takeGenericSam<Int>([{ 42 }, 1])
    takeGenericSam<Int>([{ 42 }, { null }])
}
// CASE: lambdas for generic class types
// NAMES:
// OTHER COLUMNS: Main.kt:5:9 Main.kt:6:6
class A<T, R>
fun <T, R> foo(a: A<T, R>) = a
fun <T> f(a: List<T>) = a
fun t() {
    foo { 1 }
    f({ 1 })
    val x: A<Int, Int> = foo { 1 }
}
// CASE: lambda parameters of uninferred types called
// NAMES:
fun callAny(arg: Any?) {}
fun t() {
    callAny { e -> e() }
}
// CASE: lambdas returned with Unit results
// NAMES:
// OTHER COLUMNS: Main.kt:1:38 Main.kt:2:42 Main.kt:5:62 Main.kt:6:39
fun a(): () -> Int { return { println() } }
fun b(): (() -> Unit) -> Int = { l1 -> l1() }
fun c(): () -> Int { return l@{ return@l println() } }
fun d(): () -> Int { return { "" } }
fun e(): () -> Int { return l@{ if (true) return@l 1; println() } }
fun f() { val x: () -> Int = { println() } }
fun g(): () -> Any { return { println() } }
// CASE: anonymous suspend functions as lambdas' results
// NAMES:
// OTHER COLUMNS: Main.kt:2:19
fun <T> produce(arg: () -> T): T = arg()
fun a() = produce {
    suspend fun() {}
}
fun b() { val y: Any = produce { suspend fun(): Int = 1 } }
fun c() { val x: suspend () -> Unit = produce { suspend fun() {} } }
fun d() { produce<suspend () -> Unit> { suspend fun() {} } }
fun e() { produce { fun() {} } }
// CASE: lambda of the wrong shape as an initializer
// NAMES:
// OTHER COLUMNS: Main.kt:2:24 Main.kt:3:31 Main.kt:4:29 Main.kt:6:34
fun foo(f: (Any) -> Unit) {}
val f: (Any) -> Unit = { -> }
val c: (Int, String) -> Int = fun (x) = 3
val s: suspend () -> Unit = fun () {}
fun test() {
    val w: String.() -> String = { x: String, y: Int -> "" }
    foo { -> }
}
// CASE: lambda parameter of a type other than the expected one
// NAMES:
// OTHER COLUMNS: Main.kt:14:30 Main.kt:15:30
interface Trait
class Sub : Trait
class Other
fun foo(f: (Trait) -> Unit) {}
fun interface Sam { fun f(t: Trait) }
fun sam(s: Sam) {}
fun test() {
    foo(fun(t: Sub) {})
    foo(fun(t: Other) {})
    foo { t: Sub -> }
    foo { t: Other -> }
    sam { t: Sub -> }
    sam { t: Other -> }
    val v: (Trait) -> Unit = { t: Other -> }
    val y: (Trait) -> Unit = { t: Sub -> }
}
// CASE: result of a lambda, if or call passed for a parameter
// NAMES:
// OTHER COLUMNS: Main.kt:12:21
fun foo(f: (Int) -> String) {}
fun takeString(s: String) {}
fun <T> gen(f: () -> T): T = f()
fun test(flag: Boolean) {
    foo {}
    foo { x -> x }
    takeString(run { 1 })
    takeString(gen { 1 })
    takeString(run { {} })
    takeString(if (flag) 1 else "")
    val s: String = run { 1 }
    val t: String = if (flag) 1 else ""
    val u: () -> String = {}
    val a: () -> () -> Int = fun() = {}
}
fun ret(flag: Boolean): String = if (flag) 1 else ""
// CASE: member whose fixed type parameter takes no lambda gives way to an extension
// NAMES:
class Inv<T>
class Holder {
    fun <T> mixed(box: Inv<T>, value: T) {}
}
fun <T> Holder.mixed(box: Inv<T>, value: () -> T) {}
fun test(box: Inv<String>, any: Inv<() -> String>) {
    Holder().mixed(box) { "hello" }
    Holder().mixed(any) { "hello" }
    Holder().mixed(box, "hello")
}
// CASE: null returned from a lambda expected to return Unit
// NAMES:
fun t(f: () -> Unit) {}
fun u() {
    t l@ {
        if ("0".hashCode() == 42) return@l
        return@l null
    }
    t l@ {
        return@l null
    }
    val g: () -> Unit = l@ { return@l null }
    val h: () -> Unit? = l@ { return@l null }
}
// CASE: destructuring a builder's variable doesn't fix it
// NAMES:
// OTHER COLUMNS: Main.kt:17:31 Main.kt:19:34
class Owner<T> {
    fun constrain(t: T) {}
    fun provide(): T = null!!
    fun consume(f: (T) -> Unit) {}
    fun iterable(): Iterable<T> = null!!
}
fun <OT> pcla(lambda: (Owner<OT>) -> Unit): OT = null!!
interface Base
class Scope : Base {
    operator fun component1() = 1
    operator fun component2() = 2
}
object Other : Base
fun test() {
    pcla { o ->
        o.constrain(Scope())
        val (a, b) = o.provide()
        o.consume { (c, d) -> }
        for ((e, f) in o.iterable()) {}
        o.constrain(Other)
    }
}
// CASE: illegal characters in function types' parameter names
// NAMES:
val ff: (`x:X`: Int) -> Unit = {}
val fg: ((`x;X`: Int) -> Unit) -> Unit = {}
val `<>` = 8
// CASE: destructured lambda entries named as other parameters
// NAMES:
data class A(val x: Int, val y: String)
fun foo(block: (A, A) -> Unit) {}
fun bar() {
    foo { (a, b), a -> }
    foo { a, (a, b) -> }
    foo { (_, b), _ -> }
}
// CASE: destructuring an error type
// NAMES:
fun bar() {
    val (a, b) = unresolved
    val z = { (c: Int, d: String) -> }
}
// CASE: a lambda's declared parameter type against an integer literal
// NAMES:
fun <T> bar(t: T, x: (T) -> Unit) {}
fun f() {
    bar(1) { x: String -> }
    bar(1) { x: Long -> }
    bar(1) { x: Any -> }
    bar(1) { x: Int? -> }
    bar(1) { x: Byte -> }
    bar(1000) { x: Byte -> }
}
// CASE: a lambda's declared parameter type against a fixed variable
// NAMES:
data class A(val x: Int, val y: String)
data class B(val u: Double, val w: Short)
open class Sup
class Sub : Sup()
fun <T> Iterable<T>.foo(x: (T) -> Unit) {}
fun <T> bar(t: T, x: (T) -> Unit) {}
fun test(aList: List<A>, s: Sup) {
    aList.foo { b: B -> }
    aList.foo { (a, b): B -> }
    bar(s) { x: Sub -> }
    bar(s) { x: Any -> }
}
// CASE: lambda that an overload's lambda returns analyzed already
// NAMES:
// ONLY OURS: Main.kt:11:7: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:11:15 Main.kt:6:11
@OptIn(kotlin.experimental.ExperimentalTypeInference::class)
@OverloadResolutionByLambdaReturnType
fun <T, R> Iterable<T>.foo(transform: (T) -> Iterable<R>): List<R> = listOf()
fun <T, R> Iterable<T>.foo(transform: (T) -> (MutableList<R>.() -> Unit)): List<R> = listOf()
fun testIt(l: List<Int>) {
    l.foo {
        it -> {
            add(it)
        }
    }
    l.flatMap {
        f -> {}
    }
}
// CASE: lambda ending in a statement for a type expected
// NAMES:
// OTHER COLUMNS: Main.kt:6:25
fun u() {}
fun takeInt(x: Int) {}
fun test() {
    var bar = 4
    val f: Int = run { bar += 4 }
    val g: Int = run { u() }
    val e: Unit = run { bar += 4 }
    takeInt(run { bar = 4 })
}
// CASE: anonymous function parameters past the expected ones
// NAMES:
// OTHER COLUMNS: Main.kt:1:29 Main.kt:2:33 Main.kt:3:23
val a: (String) -> String = fun String.(y) = ""
val b: String.(Int) -> String = fun(x: String, y, z) = ""
val c: () -> String = fun Int.(y) = ""
// CASE: arguments too many
// NAMES:
fun g() {}
fun h(a: Int) {}
fun t(f: () -> Unit) {
    h(1, 2) { w -> 2 }
    f() { x -> x() }
    f()
    { y -> y() }
}
// CASE: a lambda joining a lower bound
// NAMES:
// OTHER COLUMNS: Main.kt:8:28
fun <T> idx2(a: Array<out T>, e: T): Int = 0
fun <T> List<T>.idx3(e: T): Int = 0
fun <T> two(a: T, b: T): T = a
fun test(l: List<Int>) {
    val a: Int = idx2(arrayOf<Int>()) {}
    val c: Int = l.idx3 {}
    val b: Any = two(1) {}
    arrayOf<Int>().indexOf {}
    val s: String = two("") {}
}
// CASE: trailing lambda of a call missing a parameter
// NAMES:
class X<V>(provider: () -> V, trackValue: Boolean)
val c = X<String> { "e" }
// CASE: lambda of an unresolved call
// NAMES:
fun f() {
    l { y -> y > 0 }
}
// CASE: lambda resulting in a lambda that needs parameters
// NAMES:
fun t() {
    val a = { it }
    val b = { { it } }
    val c = { { 1 } }
    val d = { { x -> x } }
    val f = { { { it } } }
}
// CASE: lambda of an unresolved infix call
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class A
fun f(x: Int?, a: A) {
    1 l { y -> y > 0 }
    a l { y -> y > 0 }
    x?.let l { y -> y > 0 }
}
fun g(x : Int?) = x?.let l {
    y ->
    if (y > 0) return@l x
    y
}!!
// CASE: lambdas of a call with an erroneous type argument
// NAMES:
// OTHER COLUMNS: Main.kt:8:19
open class G<X>(f: (Int) -> Int)
fun <X> k(f: (X) -> Int) {}
fun testFun(a: Int) = 12
fun use() {
    G<Unresolved> { testFun(it) }
    run<Unresolved> { 1 }
    k<List> { 1 }
    G<Unresolved>(::testFun)
    G<List<Unresolved>> { it }
}
class C : G<Unresolved>({ testFun(it) })
// CASE: disallowed return to a lambda
// NAMES:
fun <T> noinl(f: () -> T): T = f()
fun bar(s: String) {
    val a = l@{ { return@l } }
    val b = l@{ { return@l s } }
    val c = l@{ if (true) { -> return@l } else { -> } }
    val d = l@{ noinl { return@l } }
    val e: () -> String = l@{ noinl { return@l 1 } }
    val f: () -> Any = l@{ { return@l } }
    val g: () -> Unit = l@{ noinl { return@l } }
}
// CASE: lambda for suspend and plain function-typed bounds
// NAMES:
// ONLY JETBRAINS: Main.kt:6:52: ARGUMENT_TYPE_MISMATCH
// OTHER COLUMNS: Main.kt:7:55 Main.kt:7:59
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun <K> id(x: K): K = x
fun <T : suspend (Int) -> Unit, K : T> takeSuspend(x: T, y: K) = x
fun <T : (Int) -> Unit, K : T> takeSimpleFunction(x: T, y: K) = x
fun main() {
    val x1: suspend (Int) -> Unit = takeSuspend(id { it }, { x -> x })
    val x2: (Int) -> Unit = takeSuspend(id { it }, { x -> x })
    val x3: suspend (Int) -> Unit = takeSimpleFunction(id { it }, { x -> x })
}
// CASE: ambiguous call of a lambda's uninferred argument
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER COLUMNS: Main.kt:11:27 Main.kt:11:46 Main.kt:12:27 Main.kt:12:7 Main.kt:13:28 Main.kt:13:9
class LambdaCollection<T> {
    companion object {
        operator fun <T> of(vararg block: () -> LambdaCollection<T>) = LambdaCollection<T>()
    }
}
fun f1(x: LambdaCollection<Int>) { }
fun f1(x: LambdaCollection<String>) { }
fun <T> g(vararg block: () -> LambdaCollection<T>) = LambdaCollection<T>()

fun test() {
    f1(LambdaCollection.of({ LambdaCollection() }))
    f1([{ LambdaCollection() }])
    f1(g({ LambdaCollection() }))
    f1(g({ LambdaCollection<Int>() }))
}
// CASE: lambda whose result's variable isn't inferred
// NAMES:
// ONLY JETBRAINS: Main.kt:13:25: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:10:25 Main.kt:10:7 Main.kt:11:22 Main.kt:11:8 Main.kt:12:32 Main.kt:13:19 Main.kt:13:7 Main.kt:5:8 Main.kt:6:26 Main.kt:6:8 Main.kt:7:19 Main.kt:7:8 Main.kt:8:20 Main.kt:8:8 Main.kt:9:29 Main.kt:9:8
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class LambdaCollection<T>
fun <T> id(t: T): T = t
fun <T> idv(vararg t: T): T = t[0]
fun test() {
    id { undefined() }
    id { LambdaCollection() }
    id { emptyList() }
    idv({ emptyList() })
    id { x: Int -> emptyList() }
    id(fun() = emptyList())
    id { 1; emptyList() }
    val q: Any = id { emptyList() }
    id({ emptyList() }).toString()
}
// CASE: suspend lambdas over a function-typed bound
// NAMES:
// OTHER COLUMNS: Main.kt:5:38 Main.kt:6:37
fun <T: (Int) -> Unit> f(x: T) = x
fun <T: (Int) -> Unit, K: T> h(x: T, y: K) = x
fun <T: (Int) -> Unit> g(x: T) = x
fun main() {
    val a: suspend (Int) -> Unit = f { x -> }
    val b: suspend (Int) -> Unit = h({ x -> }, { x -> })
    val c: (Int) -> Unit = g { x -> }
}
// CASE: in place lambda aliases
// NAMES:
import kotlin.contracts.*
class C(val x: Int)
@OptIn(ExperimentalContracts::class)
inline fun atMost(f: () -> Unit) { contract { callsInPlace(f, InvocationKind.AT_MOST_ONCE) }; f() }
@OptIn(ExperimentalContracts::class)
inline fun atLeast(f: () -> Unit) { contract { callsInPlace(f, InvocationKind.AT_LEAST_ONCE) }; f() }
fun later(f: () -> Unit) {}
fun t1(a: Any?) { var d: Any? = null; run { d = a }; if (d is C) a.x }
fun t2(a: Any?) { val d: Any?; run { d = a }; if (a is C) d.x }
fun t3(a: Any?) { var d: Any? = null; atLeast { d = a }; if (d is C) a.x }
fun t4(a: Any?, b: Any?) { var d: Any? = null; if (b == a.also { d = b }) { if (d is C) b.x } }
fun t5(a: Any?) { var d: Any? = null; atMost { d = a }; if (d is C) a.x }
fun t6(a: Any?) { var d: Any? = null; later { d = a }; if (d is C) a.x }
fun t7(a: Any?) { var d: Any? = null; listOf(1).forEach { d = a }; if (d is C) a.x }
fun t8(a: Any?) { var d: Any? = null; a.let { d = it }; if (d is C) a.x }
fun t9(a: Any?, b: Boolean) { var d: Any? = null; run { if (b) return@run; d = a }; if (d is C) a.x }
fun t10(a: Any?) { var d: Any? = null; run { d = a; d = null }; if (d is C) a.x }
fun t11(a: Any?) { var d: Any? = null; run { d = a }; d = null; if (d is C) a.x }
// CASE: lambda result fitting a marked and an unmarked overload
// NAMES:
// OTHER COLUMNS: Main.kt:14:9
@file:OptIn(kotlin.experimental.ExperimentalTypeInference::class)
interface A
interface B
interface C : A, B
@OverloadResolutionByLambdaReturnType
fun foo(f: () -> A): Int = 1
fun foo(f: () -> B): String = "s"
@OverloadResolutionByLambdaReturnType
fun bar(f: () -> A): Int = 1
@OverloadResolutionByLambdaReturnType
fun bar(f: () -> B): String = "s"
fun test(c: C) {
    val x: String = foo { c }
    bar { c }
}
// CASE: lambda's last statement after a jump
// NAMES:
fun a() = run { throw Exception(); 3 }
fun c(): String { val v: String = run { return ""; 3 }; return v }
fun d(): String { val v: String = run { throw Exception(); 3 }; return v }
fun h() { val v: String = run { while (true) {}; 3 } }
// CASE: stdlib suspend
// NAMES:
import kotlin.coroutines.*

fun seq() = sequence<Int> { yield(1) }

fun start(block: suspend () -> Int, c: Continuation<Int>) { block.startCoroutine(c) }
// CASE: named arguments of a function type's invoke
// NAMES:
// OTHER COLUMNS: Main.kt:2:12 Main.kt:2:19 Main.kt:3:12 Main.kt:3:20
fun f(g: (Int, x: String) -> Unit) {
    g(p1 = 1, x = "")
    g(p1 = 1, p1 = 2)
}
// CASE: lambda under !!
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f() {
    { x -> x }!!
}
// CASE: destructured lambda parameter
// NAMES:
fun f() {
    val x = run { (c, d) -> }
}
// CASE: inline parameters in another's default value
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
inline fun d0(lambda: () -> String, dlambda: () -> String = { lambda; "OK" }) { lambda() + dlambda() }
inline fun d1(lambda: () -> String, dlambda: () -> String = { lambda() }) { lambda() + dlambda() }
inline fun d2(lambda: () -> String, noinline dlambda: () -> String = { lambda() }) { lambda() + dlambda() }
inline fun d3(noinline lambda: () -> String, dlambda: () -> String = { lambda() }) { lambda() + dlambda() }
// CASE: missing arguments, at the callee
// NAMES:
class T3 { val q: (Int) -> Unit = {}; fun m(x: Int) {} }
fun f(x: Int, y: Int) {}
class B(val a: Int)
fun u(g: (Int) -> Unit, t: T3) {
    f(y = 1)
    g()
    t.q()
    t.m()
    B()
    (g)()
    java.util.ArrayList<Int>().add()
}
// CASE: a lambda's bare type variable isn't fixed to the Nothing of a null argument
// NAMES:
// OTHER COLUMNS: Main.kt:6:7
fun <E> f(arg: E?, fn: E): E = TODO()
fun <K> id(it: K) = it
fun t1() { val x = f(null) { "" }; x() }
fun t2(s: String?) {
    id(if (s != null) ({ "" }) else f(null) { "" })
    s.length
}
