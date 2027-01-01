// The four functions accepted by #740 but refused by both Kotlin and its parent.
// https://github.com/smolcars/bloody-kotlin/pull/740#issuecomment-8260649211
// Compile each CASE with this shared header. An error in one must not hide another.
class C<T>(val v: T)
open class An
class Dog : An()
class Nope
fun <T> cell(x: T) = C(x)
fun <T> id(x: T): T = x
fun <T> make(f: () -> C<T>): C<T> = f()
fun <T> later(f: () -> T): T = f()
inline fun <R> inner(f: () -> R): R = f()
fun <A, R> given(x: A, f: (A) -> R): R = f(x)
fun <T> maybe(f: () -> T): T? = if (System.nanoTime() == 0L) null else f()
fun <T> two(a: () -> C<T>, b: () -> C<T>): C<T> { a(); return b() }
fun <T> overn(n: Int, f: () -> C<T>): C<T> = f()
fun <T> overn(n: Long, f: () -> C<T>): C<T> = f()
fun show(f: () -> Unit) { try { f() } catch (e: Exception) { println(e.javaClass.name) } }
inline fun <reified T> runBuilder(noinline f: (Boolean) -> List<T>) {
    println(kotlin.reflect.typeOf<T>().toString().substringBefore(" ("))
    for (b in listOf(false, true)) println(try { f(b) } catch (e: Throwable) { e.javaClass.simpleName })
}

// CASE: reject nested returns seed 2 483
fun f483(b: Boolean, s: String, ns: String?, i: Int, l: Long, nlg: Long?, an: An, dog: Dog, na: Any?) = if (b) overn(i) a4065@{ return@a4065 given(nlg) a4066@{ x -> if (!b) return@a4066 C<Int>(1); if (!b) return@a4066 C(an); later a4067@{ if (!b) return@a4067 C(dog); C(null) } } } else overn(l) a4068@{ given(nlg) a4069@{ x -> if (!b) return@a4069 C(i); if (!b) return@a4069 cell(2L); later a4070@{ if (b) return@a4070 cell(an); id(C(l)) } } }
fun main() { println("accepted") }

// CASE: reject nested returns seed 5 636
fun f636(b: Boolean, s: String, ns: String?, i: Int, l: Long, nlg: Long?, an: An, dog: Dog, na: Any?) = inner a5266@{ if (b) return@a5266 C<Long?>(nlg); inner a5267@{ return@a5267 (maybe a5268@{ if (i == 3) return@a5268 C<Dog>(dog); make a5269@{ if (b) return@a5269 C(null); C((s as Any)) } } ?: make a5270@{ if (b) return@a5270 C<Int>(i); return@a5270 C<Any>((s as Any)) }) } }
fun main() { println("accepted") }

// CASE: reject nested returns seed 5 1030
fun f1030(b: Boolean, s: String, ns: String?, i: Int, l: Long, nlg: Long?, an: An, dog: Dog, na: Any?) = two(a8400@{ inner a8401@{ if (i == 3) return@a8400 given(1) a8402@{ x -> if (i == 3) return@a8402 (maybe a8403@{ if (!b) return@a8403 C(nlg); if (!b) return@a8403 C(nlg); C<Int>(1) } ?: C<Long>(2L)); return@a8402 when (i) { 3 -> C(s); else -> id(C(i)) } }; (maybe a8404@{ if (!b) return@a8404 C<Nothing?>(null); make a8405@{ if (b) return@a8405 id(C(dog)); cell(null) } } ?: C(ns)) } }, a8406@{ C(i) })
fun main() { println("accepted") }

// CASE: reject nested returns seed 8 856
fun f856(b: Boolean, s: String, ns: String?, i: Int, l: Long, nlg: Long?, an: An, dog: Dog, na: Any?) = inner a6639@{ if (i == 3) return@a6639 id(C(i)); inner a6640@{ if (!b) return@a6640 (maybe a6641@{ if (!b) return@a6641 C(na); make a6642@{ if (i == 3) return@a6642 cell(na); if (!b) return@a6642 cell(null); id(C(ns)) } } ?: later a6643@{ if (!b) return@a6643 C(s); C(l) }); make a6644@{ if (i == 3) return@a6644 C((s as Any)); overn(i) a6645@{ if (b) return@a6645 C<String>(s); C(1) } } } }
fun main() { println("accepted") }

// CASE: run builder returned by label
fun main() {
    val xs = later { return@later buildList { add(1) } }
    println(xs)
}

// CASE: run labeled branches used in a range
fun test(b: Boolean) = inner outer@{
    if (b) return@outer later { 1 }
    2L
} in 0..2
fun main() {
    println(test(false))
    println(test(true))
}

// Builder regressions introduced by #725 (a7ddedbc9), grouped by cause (parent 6e174a70e agreed with Kotlin 2.5.0).

// Cause 1: unused nested branches (try/when/if) infer the wrong element type, refuse a nested builder, or fail verification.
// CASE: run pr725 unused try branch wrong type
class B { fun f(b: Boolean) = buildList { try { removeFirst() } catch (e: Exception) { if (b) { listOf(1) } else { removeAt(0) } }; println() } }
fun main() { runBuilder { B().f(it) } }

// CASE: run pr725 unused nested builder refused
class B { fun f(b: Boolean) = buildList { if (b) { buildList { get(0); add(1) } } else { if (b) { "s" } else { removeLast() } }; println() } }
fun main() { runBuilder { B().f(it) } }

// CASE: run pr725 unused try branch verify error
class B { fun f(b: Boolean) = buildList { if (b) { try { if (b) { listOf(1) } else { removeLast() } } catch (e: Exception) { 2L } }; println() } }
fun main() { runBuilder { B().f(it) } }

// Cause 2: unused branches with unconstrained elements are wrongly accepted.
// CASE: reject pr725 unconstrained try branches
class B { fun f(b: Boolean) = buildList { try { if (b) { removeLast() } else { removeFirst() } } catch (e: Exception) { removeFirst() }; println() } }
fun main() { println("accepted") }

// Cause 3: elvis of two builder elements loses its solver variable (refused, widens element type, or fails verification).
// CASE: run pr725 elvis of elements refused
class B { fun f(b: Boolean) = buildList { val x = removeAt(0) ?: removeLast(); val z: String? = x } }
fun main() { runBuilder { B().f(it) } }

// CASE: run pr725 elvis of elements widens to any
class B { fun f(b: Boolean) = buildList { add(1); val y = get(0) ?: removeLast(); add(y ?: 2L) } }
fun main() { runBuilder { B().f(it) } }

// CASE: run pr725 elvis with return verify error
class B { fun f(b: Boolean) = buildList { add(1); val y = get(0) ?: (if (b) get(0) else return@buildList); if (y is Int) add(y) } }
fun main() { runBuilder { B().f(it) } }

// Cause 4: member or overloaded call on an unfixed joined builder element is wrongly accepted.
// CASE: reject pr725 member call on joined element
class B { fun f(b: Boolean) = buildList { if (b) { val s: String = removeAt(0) }; val x = if (b) { removeAt(0) } else { removeFirst() }; x?.length } }
fun main() { println("accepted") }

// CASE: reject pr725 println overload on elvis element
class B { fun f(b: Boolean) = buildList { if (b) { val x: Any = removeAt(0) }; val y = removeAt(0) ?: removeLast(); println(y) } }
fun main() { println("accepted") }

// Cause 5: impossible `is` check or `==` comparison on a joined builder element is wrongly accepted.
// CASE: reject pr725 impossible is on elvis element
class B { fun f(b: Boolean) = buildList { add(1); val y = get(0) ?: removeLast(); if (y is String) println(y.length) } }
fun main() { println("accepted") }

// CASE: reject pr725 impossible eq on elvis element
class B { fun f(b: Boolean) = buildList { add("a"); val y = get(0) ?: removeLast(); if (y == 1) println(y) } }
fun main() { println("accepted") }

// Cause 6: value-used branch in `try` or `var` reassignment after element join is wrongly refused.
// CASE: run pr725 value try with numeric literals
class B { fun f(b: Boolean) = buildList { val x = try { if (b) { removeLast() } else { 2L } } catch (e: Exception) { 1 }; println() } }
fun main() { runBuilder { B().f(it) } }

// CASE: run pr725 var reassigned after element join
class B { fun f(b: Boolean) = buildList { val s: String = get(0); var y = if (b) get(0) else removeLast(); if (b) y = get(0); if (y != null) add(y) } }
fun main() { runBuilder { B().f(it) } }

// Cause 7: invalid `add` of a branch incompatible with an earlier bound is wrongly accepted.
// CASE: reject pr725 invalid add branch beside bound
class B { fun f(b: Boolean) = buildList { if (b) { val s: String = removeAt(0) }; add(if (b) listOf(1) else removeLast()) } }
fun main() { println("accepted") }

// CASE: run writes beside a hidden setter
open class Parent
class Child : Parent()
var Parent.hue: String
    @JvmName("parentHue") get() = "parent"
    @JvmName("parentHue") set(value) { println("parent $value") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var Child.hue: String
    @JvmName("childHue") get() = "child"
    @JvmName("childHue") set(value) { println("child $value") }
fun main() {
    val r = Child()
    with(r) { hue = "1"; println(hue) }
    r.hue = "2"
    println(r.hue)
}

// CASE: reject writes with only a hidden setter
class Child
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var Child.hue: String get() = "child"; set(value) { println("child $value") }
fun main() { with(Child()) { hue = "1" } }

// CASE: reject an update that reads the one with a hidden setter
open class Parent
class Child : Parent()
var Parent.size: Int
    @JvmName("parentSize") get() = 1
    @JvmName("parentSize") set(value) { println("parent $value") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var Child.size: Int
    @JvmName("childSize") get() = 2
    @JvmName("childSize") set(value) { println("child $value") }
fun main() { Child().size += 1 }

// CASE: run a global property behind members of a receiver that may be null
class Child
class Scope { var Child.size: Int get() = 1; set(value) { println("member $value") } }
var size: Int = 5
fun main() {
    with(null as Scope?) { with(Child()) { size = 7; println(size); size += 1; println(size) } }
    with(Scope()) { with(Child()) { size = 9; println(size) } }
}

// CASE: run references and calls behind members of a receiver that may be null
class Child
class Scope { var Child.size: Int get() = 1; set(value) { println("member $value") }; val Child.area: () -> Int get() = { 2 }; val Child.width: Int get() = 3 }
var size: Int = 5
fun area() = 6
fun Child.width() = 7
fun main() {
    with(null as Scope?) {
        with(Child()) { val p = ::size; p.set(8); println(p.get()); println(area()); println(width()); println(this.width()) }
        println(Child().width())
    }
}

// CASE: reject a call of a value that is no function of a receiver that may be null
class Child
class Scope { val Child.size: Int get() = 1 }
fun main() { with(null as Scope?) { println(Child().size()) } }

// CASE: reject a reference to one of two equally specific properties
open class Parent
var Parent.size: Int get() = 1; set(value) {}
@get:JvmName("anySize") @set:JvmName("anySize") var <T : Parent> T.size: Int get() = 2; set(value) {}
fun main() {
    val size = Parent()::size
    println(size.get())
}

// CASE: run references to functions behind members of a receiver that may be null
open class Parent
class Child : Parent()
class Scope { val Child.size: Int get() = 1; val Child.area: Int get() = 2; val Child.width: Int get() = 3 }
fun Child.size(i: Int) = i + 10
val Parent.area: Int get() = 20
fun Child.area(i: Int = 21): Int = i
val Child.width: Int get() = 30
fun Parent.width(): Int = 31
fun take(f: () -> Int) = println(f())
fun main() {
    with(null as Scope?) {
        with(Child()) { println(::size.name); println((::size)(1)); take(::area); take(this::width); println(let(Child::area)) }
    }
}

// CASE: reject a reference to a function and a property that fit alike behind a receiver that may be null
class Child
class Scope { val Child.size: Int get() = 1 }
val Child.size: Int get() = 2
fun Child.size(): Int = 3
fun take(f: () -> Int) = println(f())
fun main() { with(null as Scope?) { take(Child()::size) } }

// CASE: reject a call of a hidden value beside a function that takes something else
class Child
@get:Deprecated("", level = DeprecationLevel.HIDDEN) val Child.size: (Int) -> Int get() = { it }
fun Child.size(i: String) = 3
fun main() { val r: Child? = null; println(r.size(2)) }
