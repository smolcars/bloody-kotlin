// CASE: CL ref element
// NAMES: -XXLanguage:+CollectionLiterals
class MyList<T> {
    companion object {
        operator fun <T> of(vararg t: T): MyList<T> = MyList()
    }
}
fun String.twice() = this + this
fun takeMyList(l: MyList<String>) {}
fun takeList(l: List<String>) {}
fun test() {
    takeMyList([""::twice])
    takeMyList([String::twice])
    takeList([String::twice])
    val x: MyList<String> = [String::twice]
}
// CASE: CL no candidate
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER COLUMNS: Main.kt:14:15 Main.kt:15:15 Main.kt:16:15 Main.kt:17:15 Main.kt:18:15 Main.kt:19:15
class MyList<T> {
    companion object {
        operator fun <T1> of(vararg vals: T1): MyList<T1> = MyList<T1>()
    }
}
class OtherList<K> {
    companion object {
        operator fun <K1> of(vararg vals: K1): OtherList<K1> = OtherList<K1>()
    }
}
fun acceptList(l: MyList<String>) = Unit
fun acceptList(l: OtherList<String>) = Unit
fun test() {
    acceptList([1, 2, 3])
    acceptList(["1", "2", "3"])
    acceptList([])
    acceptList([1, undefinedX])
    acceptList([undefinedX])
    acceptList([{ 1 }])
}
// CASE: a literal that fits neither plus nor plusAssign
// NAMES: -XXLanguage:+CollectionLiterals
class MyList<T> {
    companion object {
        operator fun <K> of(vararg k: K) = MyList<K>()
    }
    operator fun plus(other: MyList<T>): MyList<T> = this
}
operator fun <U> MyList<U>.plusAssign(other: MyList<U>) { }
fun test() {
    var x: MyList<Int> = [1, 2, 3]
    x += [1, 2, 3]
    x += ["string"]
}
// CASE: a generic reference in literals of overloads
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER COLUMNS: Main.kt:15:21 Main.kt:15:23
class A {
    fun interface Sam { fun foo(): String }
    companion object { operator fun of(vararg sams: Sam): A = A() }
}
class B {
    fun interface Sam { fun foo(): Int }
    companion object { operator fun of(vararg sams: Sam): B = B() }
}
fun ab(a: A) = 1
fun ab(b: B) = "A"
fun <T : Number> materializeNumber(): T = null!!
fun <T> materialize(): T = null!!
fun t() {
    val a3: String = ab([::materializeNumber])
    val a4: Int = ab([::materialize])
}
// CASE: a literal that ends a try block
// NAMES: -XXLanguage:+CollectionLiterals
fun t() {
    val a: MutableCollection<*> = try {
        [1, 2, 3]
    } catch (e: Throwable) {
        mutableSetOf("!")
    }
    val b: MutableCollection<*> = if (true) [1, 2, 3] else mutableSetOf("!")
}
// CASE: branches of a generic call and a literal for another class
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER COLUMNS: Main.kt:9:24
fun cond() = true
fun t() {
    val a: Set<*> = when {
        cond() -> mutableListOf()
        else -> [42]
    }
    val b: Set<*> = if (cond()) mutableListOf() else [42]
    val c: Set<*> = when {
        cond() -> setOf()
        else -> [42]
    }
    val d: List<Int> = if (cond()) listOf() else emptySet()
}
// CASE: an elvis of generic calls of different classes
// NAMES: -XXLanguage:+CollectionLiterals
fun <T> id(t: T): T = t
fun <T> nid(t: T): T? = t
fun <T> nullableSet(): Set<T>? = null
fun t() {
    val a = id(nullableSet()) ?: nid(["!"])
    val b = id(nullableSet()) ?: listOf("!")
    val c = nullableSet() ?: nid(listOf("!"))
}
// CASE: a literal below variables bounded by two instances of one class
// NAMES: -XXLanguage:+CollectionLiterals
fun <K1 : K2, K2, K3 : K2> throughDeclared(k: K1, vararg lam: (K3) -> Unit) { }
fun <T> mset(): MutableSet<T> = mutableSetOf()
fun test() {
    throughDeclared([], { it: MutableSet<Int> -> }, { it: MutableSet<String> -> })
    throughDeclared([], { it: Set<Int> -> }, { it: Set<String> -> })
    throughDeclared(mset(), { it: Set<Int> -> }, { it: Set<String> -> })
    throughDeclared([], { it: List<Int> -> }, { it: Set<String> -> })
}
// CASE: a val with plus only
// NAMES: -XXLanguage:+CollectionLiterals
class C(val d: MutableIterable<Int>) {
    fun test() {
        d += [4, 5, 6]
    }
}
// CASE: a when condition that passes a literal
// NAMES: -XXLanguage:+CollectionLiterals
fun <T> id(t: T): T = t
fun test() {
    when ([1, 2, 3]) {
        id([]) -> { }
        id(["!"]) -> { }
    }
}
// CASE: a literal returned for Unit
// NAMES: -XXLanguage:+CollectionLiterals
fun returnUnit() {
    return [1, 2, 3]
}
// CASE: operator of parameters of types that don't resolve
// NAMES: -XXLanguage:+CollectionLiterals
class ErrorRegular {
    companion object {
        operator fun of(p1: Unresolved, vararg ps: Int): ErrorRegular = ErrorRegular()
    }
}
class ErrorSame {
    companion object {
        operator fun of(p1: Unresolved, vararg ps: Unresolved): ErrorSame = ErrorSame()
    }
}
// CASE: a spread literal that doesn't resolve
// NAMES: -XXLanguage:+CollectionLiterals
annotation class Anno(val x: Int)
fun foo() {
    Anno(*[])
}
// CASE: a builder's variable with a declared bound
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER COLUMNS: Main.kt:10:15
interface Box<T> {
    var x: T
}
fun <Z : Set<Int>> buildBox(block: Box<Z>.() -> Unit): Box<Z> = TODO()
fun <Z : MutableCollection<Int>> buildBox2(block: Box<Z>.() -> Unit): Box<Z> = TODO()
fun test() {
    buildBox { x = [] }
    buildBox { x = ["!"] }
    buildBox { x = [42] }
    buildBox2 { x = [] }
    buildBox2 {
        x = mutableSetOf()
        x = []
    }
    buildBox2 {
        x = mutableSetOf()
        x = ["!"]
    }
}
// CASE: a lambda's literal whose variable the expected type fixes
// NAMES: -XXLanguage:+CollectionLiterals
class MyList<T> {
    companion object {
        operator fun <K> of(vararg k: K) = MyList<K>()
    }
}
fun <U> runLike(block: () -> MyList<U>) = block()
fun f(): MyList<String> = runLike { [1, "2"] }
// CASE: a when's literal branch before the others
// NAMES: -XXLanguage:+CollectionLiterals
fun cond(): Boolean = true
fun test() {
    val a = when {
        cond() -> []
        else -> mutableSetOf<Int>()
    }
    val b = when {
        cond() -> []
        cond() -> setOf<Int>()
        else -> mutableSetOf<Int>()
    }
    val c: MutableSet<Int> = a
}
// CASE: nested ifs and whens of literals
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun cond(): Boolean = true
fun test() {
    when {
        cond() -> setOf<Int>()
        else -> when {
            cond() -> setOf<String>()
            else -> []
        }
    }
    when {
        cond() -> when {
            cond() -> setOf<Int>()
            else -> []
        }
        else -> mutableSetOf<Int>()
    }
    val x = if (cond()) (if (cond()) [] else setOf(1)) else mutableSetOf(2)
    val y = if (cond()) (if (cond()) [] else setOf(1)) else setOf(2)
}
// CASE: an if's literals passed to overloads
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER COLUMNS: Main.kt:12:6 Main.kt:6:6 Main.kt:9:6
fun f(a: Set<Int>): Int = 1
fun f(a: String): String = ""
fun k(a: Set<Int>): Int = 1
fun k(a: Collection<Int>): String = ""
fun t(c: Boolean, s: Set<Int>) {
    f(if (c) [1] else [2])
    f(if (c) [] else [])
    f(if (c) [1] else s)
    f(if (c) [1] else 1)
    f(if (c) "" else [])
    val y: Int = k(if (c) [1] else [2])
    f(when { c -> [1]; else -> if (c) [] else [3] })
    [setOf(1)] + if (c) [[]] else [[4, 5, 6]]
    [1] + if (c) [] else []
}
// CASE: a lambda's literal among a generic call's arguments
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER COLUMNS: Main.kt:6:18 Main.kt:6:23
fun <T> id(t: T): T = t
fun <X> select(vararg x: X): X = x[0]
class Generic<T>
fun <D> expectGeneric(d: Generic<D>) = Unit
fun test() {
    expectGeneric(run {
        ["!"]
    })
    val s: Set<Int> = select(run { [1] }, setOf<Int>())
    select(id(select(run { [] }, mutableSetOf<Int>())), setOf<Int>())
    val m: MutableSet<Int> = select(run { val q = 1; [q] }, mutableSetOf<Int>())
    val d: Generic<String> = run { ["!"] }
}
// CASE: a reference in a literal for a variable bounded by a function type
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER COLUMNS: Main.kt:14:6 Main.kt:14:9
interface X
interface Y
object Z : X, Y
fun X.d(): Int = 0
fun Y.d(): Long = 0
fun X.e(): Int = 0
fun Y.e(): String = ""
fun <T : () -> Int> g(x: List<T>) { }
fun <T : () -> Int> f(x: List<T>) { }
@JvmName("fs") fun <T : () -> String> f(x: List<T>) { }
fun test() {
    g([Z::d])
    f([Z::d])
    f([Z::e])
}
// CASE: a literal spread for a generic vararg
// NAMES: -XXLanguage:+CollectionLiterals
fun <T> takeTs(vararg ts: T) { }
fun test() {
    takeTs(*["a", "b"])
    takeTs(1, *[2, 3])
    takeTs<String>(*[1])
}
// CASE: a call after a collection literal
// NAMES: -XXLanguage:+EagerLambdaAnalysis -XXLanguage:+CollectionLiterals
fun test() {
    listOf(1, 2, 3).flatMap {
        if (it % 2 == 0) return@flatMap [it]
        listOf()
    }
    listOf(1, 2, 3).flatMap {
        if (it % 2 == 0) return@flatMap []
        sequenceOf(it)
    }
}
// CASE: cast in a collection literal argument
// NAMES: -XXLanguage:+CollectionLiterals
fun <T> foo(s: Set<T>, x: Int) { }
fun <T> foo(s: Sequence<T>, x: String) { }
fun <T> bar(t: T, x: Int) { }
fun <T> bar(t: T, x: String) { }
fun test(x: Any, y: Any) {
    foo([x as String], x)
    bar([y as String], y)
}
// CASE: a call compared with a collection literal
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER COLUMNS: Main.kt:2:32 Main.kt:3:24
fun test(l: List<Int>) {
    val a = [1, 2, 3] == listOf()
    val b = l == listOf()
    val c = [1, 2] == [1]
}
// CASE: collection literal elements
// NAMES: -XXLanguage:+CollectionLiterals
// OTHER COLUMNS: Main.kt:21:10
interface X
interface Y
object Z : X, Y
class LC<T> {
    companion object {
        operator fun <T> of(vararg block: () -> LC<T>) = LC<T>()
    }
}
fun X.c(): LC<String> = []
fun Y.c(): LC<Y> = []
fun X.d(): Int = 0
fun Y.d(): Long = 0
fun g1(x: LC<Int>) { }
fun f1(x: LC<Int>) { }
fun f1(x: LC<String>) { }
fun f2(x: List<() -> Int>) { }
fun f2(x: List<() -> String>) { }
fun test() {
    f1([Z::c])
    f2([Z::d])
    g1([Z::c])
}
