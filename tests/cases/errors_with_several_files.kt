// CASE: operators without types in another file
// NAMES:
// FILE: ops.kt
package p

import kotlin.reflect.KProperty

class V(val x: Int) {
    operator fun plus(o: V) = V(x + o.x)
    operator fun minus(o: V) = V(x - o.x)
    operator fun times(k: Int) = V(x * k)
    operator fun rem(o: V) = V(x % o.x)
    operator fun unaryMinus() = V(-x)
    operator fun not() = x == 0
    operator fun inc() = V(x + 1)
    operator fun get(i: Int) = x + i
    operator fun invoke(s: String) = s.length + x
    operator fun contains(i: Int) = i < x
    operator fun compareTo(o: V) = x.compareTo(o.x)
    operator fun component1() = x
    operator fun component2() = "v$x"
    operator fun rangeTo(o: V) = VRange(this, o)
}

class VRange(val a: V, val b: V) {
    operator fun iterator() = VIter(a.x, b.x)
}

class VIter(var i: Int, val end: Int) {
    operator fun hasNext() = i <= end
    operator fun next() = V(i++)
}

class Grid {
    val cells = mutableMapOf<Int, String>()
    operator fun set(i: Int, s: String) = cells.put(i, s)
    operator fun get(i: Int) = cells[i] ?: ""
}

class Acc {
    var total = 0
}

operator fun Acc.plusAssign(k: Int) = Unit.also { total += k }

class Twice(val v: Int) {
    operator fun getValue(thisRef: Any?, p: KProperty<*>) = v * 2
}

class Provider(val v: Int) {
    operator fun provideDelegate(thisRef: Any?, p: KProperty<*>) = Twice(v)
}

fun twice(v: Int) = Provider(v)

operator fun String.times(n: Int) = this + n
operator fun V.div(k: Int) = V(x / k)
// FILE: use.kt
package q

import p.*

fun use(): String {
    val a = V(1)
    val b = V(2)
    val c = a + b - a * 3
    val d = -c
    val e = !d
    var f = a
    f++
    val g = a[1] + a("xy")
    val h = 3 in a
    val i = a < b
    val (j, k) = b
    var sum = 0
    for (v in a..b) sum += v.x
    val grid = Grid()
    grid[1] = "one"
    val l = grid[1].length
    val acc = Acc()
    acc += 2
    val m by twice(4)
    val n = "ab" * 2
    val o = b / 2
    return "$c $d $e $f $g $h $i $j ${k.length} $sum $l ${acc.total} ${m + 1} ${n.length} ${o.x}"
}

fun wrong() {
    val s: String = V(1) + V(2)
    val (x, y) = V(1)
    val u: Int = y
    for (v in V(1)..V(2)) {
        val w: String = v
    }
    val z: String = 1 in V(2)
    val r: String = V(1)[0]
    val t: String = Grid().set(1, "")
}
// CASE: overloads and conflicts in another file
// NAMES:
// OTHER COLUMNS: base.kt:21:1 base.kt:22:1 checked.kt:12:1 checked.kt:13:1 checked.kt:22:5 checked.kt:23:5 checked.kt:26:6
// FILE: base.kt
package p

open class Base {
    fun <T> some(s: String): T = TODO()
}

interface A {
    fun a(arg: Int) {}
}

interface B {
    fun <T> a(arg: Int) {}
}

open class Bad {
    fun q(x: Int) {}
    fun q(x: Int) {}
}

fun dup(x: Int) {}
val shared = 1
class Twice
private fun priv(x: Int) {}
fun main() {}
// FILE: checked.kt
package p

class Derived : Base() {
    fun some(s: String): Int = 1
}

interface C : A, B

class FromBad : Bad()

fun dup(x: Int) {}
val shared = 2
class Twice
fun priv(x: Int) {}
fun main() {}

class Own {
    fun h(x: Int) {}
    fun h(x: Int) {}
    fun f(x: List<String>) {}
    fun f(x: List<Int>) {}
    class Inner
    class Inner
}

data class Pair2(val a: Int, val b: Int) {
    fun component1(): Int = 0
}

fun top(x: Int) {}
fun top(x: Int) {}
// FILE: other.kt
package r

fun z() {}
fun z() {}

class Y : p.Base() {
    fun some(s: String): Int = 1
}
// CASE: an invoke operator in another file
// NAMES:
// OTHER COLUMNS: use.kt:10:10
// FILE: decl.kt
package p

class W {
    operator fun plusAssign(x: Int) {}
    operator fun plus(x: Int) = "s"
}

class WArr {
    operator fun get(i: Int) = W()
    operator fun set(i: Int, w: W) {}
}

class Getter {
    operator fun invoke(i: Int) = 1
}

class A2 {
    val get = Getter()
}

interface I {
    operator fun get(i: Int): Any
}

open class B {
    open operator fun get(i: Int) = "s"
}

open class C : B()

class A3 : C(), I

interface P {
    operator fun plus(i: Int): Any
}

interface Q {
    operator fun plus(i: Int) = "s"
}
// FILE: use.kt
package p

fun f() {
    var w = W()
    w += 1
    val arr = WArr()
    arr[0] += 1
}

operator fun A2.get(i: Int) = 0

fun g() {
    val s: String = A3()[0]
}

fun <T> h(x: T) where T : P, T : Q {
    val s: String = x + 1
}
// CASE: a qualifier from two star imports
// NAMES:
// ONLY JETBRAINS: test3.kt:3:19: UNRESOLVED_REFERENCE
// FILE: some/Map.kt
package some

class Map {
    companion object {
        fun of() = 42
    }
}
// FILE: other/Map.kt
package other

class Map
// FILE: test.kt
import java.util.*
import some.*

fun test() = Map.of()
// FILE: test2.kt
import java.util.*
import other.*

fun test2() = Map.of()
// FILE: test3.kt
import java.util.*

fun test3() = Map.of<String, String>()
// FILE: test4.kt
import some.Map

fun test4() = Map.of()
// CASE: a DSL marker on types
// NAMES:
@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.TYPE)
annotation class M

@M
class A {
    fun a() {}
}

class B {
    fun b() {}
}

fun outer(block: A.() -> Unit) = A().block()
fun inner(block: (@M B).() -> Unit) = B().block()
fun marked(block: (@M A).() -> Unit) = A().block()

fun f() {
    outer {
        inner {
            a()
            b()
            this@outer.a()
        }
    }
    inner {
        marked {
            b()
            a()
        }
    }
}
// CASE: DSL markers used by files that are checked at the same time
// NAMES:
// OTHER ORDER: kotlinc sorts the files by name, and ours keeps the order in which they are given
// FILE: f0.kt
class C0 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f1.kt
class C1 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f2.kt
class C2 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f3.kt
class C3 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f4.kt
class C4 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f5.kt
class C5 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f6.kt
class C6 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f7.kt
class C7 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f8.kt
@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
annotation class M0
@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
annotation class M1
@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
annotation class M2
@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
annotation class M3
@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
annotation class M4
@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
annotation class M5
@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
annotation class M6
@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
annotation class M7
// FILE: f9.kt
class C9 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f10.kt
class C10 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f11.kt
class C11 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f12.kt
class C12 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f13.kt
class C13 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f14.kt
class C14 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// FILE: f15.kt
class C15 {
    @M0 val p0 = 1
    @M0 fun f0() {}
    @M1 val p1 = 1
    @M1 fun f1() {}
    @M2 val p2 = 1
    @M2 fun f2() {}
    @M3 val p3 = 1
    @M3 fun f3() {}
    @M4 val p4 = 1
    @M4 fun f4() {}
    @M5 val p5 = 1
    @M5 fun f5() {}
    @M6 val p6 = 1
    @M6 fun f6() {}
    @M7 val p7 = 1
    @M7 fun f7() {}
}
// CASE: opt-in in files that are checked at the same time
// NAMES:
// OTHER ORDER: kotlinc sorts the files by name, and ours keeps the order in which they are given
// FILE: exp.kt
@RequiresOptIn annotation class Exp
@Exp fun exp() {}
// FILE: f0.kt
@OptIn(Exp::class) fun a0() = exp()
fun b0() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c0() {}
// FILE: f1.kt
@OptIn(Exp::class) fun a1() = exp()
fun b1() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c1() {}
// FILE: f2.kt
@OptIn(Exp::class) fun a2() = exp()
fun b2() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c2() {}
// FILE: f3.kt
@OptIn(Exp::class) fun a3() = exp()
fun b3() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c3() {}
// FILE: f4.kt
@OptIn(Exp::class) fun a4() = exp()
fun b4() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c4() {}
// FILE: f5.kt
@OptIn(Exp::class) fun a5() = exp()
fun b5() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c5() {}
// FILE: f6.kt
@OptIn(Exp::class) fun a6() = exp()
fun b6() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c6() {}
// FILE: f7.kt
@OptIn(Exp::class) fun a7() = exp()
fun b7() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c7() {}
// FILE: f8.kt
@OptIn(Exp::class) fun a8() = exp()
fun b8() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c8() {}
// FILE: f9.kt
@OptIn(Exp::class) fun a9() = exp()
fun b9() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c9() {}
// FILE: f10.kt
@OptIn(Exp::class) fun a10() = exp()
fun b10() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c10() {}
// FILE: f11.kt
@OptIn(Exp::class) fun a11() = exp()
fun b11() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c11() {}
// FILE: f12.kt
@OptIn(Exp::class) fun a12() = exp()
fun b12() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c12() {}
// FILE: f13.kt
@OptIn(Exp::class) fun a13() = exp()
fun b13() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c13() {}
// FILE: f14.kt
@OptIn(Exp::class) fun a14() = exp()
fun b14() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c14() {}
// FILE: f15.kt
@OptIn(Exp::class) fun a15() = exp()
fun b15() {
    @OptIn(Exp::class) fun local() = exp()
    local()
}
@OptIn() fun c15() {}
// CASE: operators without types in a fragment that another one refines
// NAMES: -Xmulti-platform -Xfragments=base,common,jvm -Xfragment-refines=common:base,jvm:common -Xfragment-sources=base:$SRC/ops.kt,common:$SRC/use.kt,jvm:$SRC/Main.kt
// FILE: ops.kt
package p

import kotlin.reflect.KProperty

class V(val x: Int) {
    operator fun plus(o: V) = V(x + o.x)
    operator fun minus(o: V) = V(x - o.x)
    operator fun times(k: Int) = V(x * k)
    operator fun rem(o: V) = V(x % o.x)
    operator fun unaryMinus() = V(-x)
    operator fun not() = x == 0
    operator fun inc() = V(x + 1)
    operator fun get(i: Int) = x + i
    operator fun invoke(s: String) = s.length + x
    operator fun contains(i: Int) = i < x
    operator fun compareTo(o: V) = x.compareTo(o.x)
    operator fun component1() = x
    operator fun component2() = "v$x"
    operator fun rangeTo(o: V) = VRange(this, o)
}

class VRange(val a: V, val b: V) {
    operator fun iterator() = VIter(a.x, b.x)
}

class VIter(var i: Int, val end: Int) {
    operator fun hasNext() = i <= end
    operator fun next() = V(i++)
}

class Grid {
    val cells = mutableMapOf<Int, String>()
    operator fun set(i: Int, s: String) = cells.put(i, s)
    operator fun get(i: Int) = cells[i] ?: ""
}

class Acc {
    var total = 0
}

operator fun Acc.plusAssign(k: Int) = Unit.also { total += k }

class Twice(val v: Int) {
    operator fun getValue(thisRef: Any?, p: KProperty<*>) = v * 2
}

class Provider(val v: Int) {
    operator fun provideDelegate(thisRef: Any?, p: KProperty<*>) = Twice(v)
}

fun twice(v: Int) = Provider(v)

operator fun String.times(n: Int) = this + n
operator fun V.div(k: Int) = V(x / k)
// FILE: use.kt
package q

import p.*

fun use(): String {
    val a = V(1)
    val b = V(2)
    val c = a + b - a * 3
    val d = -c
    val e = !d
    var f = a
    f++
    val g = a[1] + a("xy")
    val h = 3 in a
    val i = a < b
    val (j, k) = b
    var sum = 0
    for (v in a..b) sum += v.x
    val grid = Grid()
    grid[1] = "one"
    val l = grid[1].length
    val acc = Acc()
    acc += 2
    val m by twice(4)
    val n = "ab" * 2
    val o = b / 2
    return "$c $d $e $f $g $h $i $j ${k.length} $sum $l ${acc.total} ${m + 1} ${n.length} ${o.x}"
}

fun wrong() {
    val s: String = V(1) + V(2)
    val (x, y) = V(1)
    val u: Int = y
    for (v in V(1)..V(2)) {
        val w: String = v
    }
    val z: String = 1 in V(2)
    val r: String = V(1)[0]
    val t: String = Grid().set(1, "")
}
// FILE: Main.kt
fun main() = println(q.use())
// CASE: overloads and conflicts in another fragment
// NAMES: -Xmulti-platform -Xfragments=base,jvm -Xfragment-refines=jvm:base -Xfragment-sources=base:$SRC/base.kt,jvm:$SRC/checked.kt,jvm:$SRC/other.kt
// ONLY OURS: checked.kt:11:1: CONFLICTING_OVERLOADS
// ONLY OURS: checked.kt:12:1: REDECLARATION
// ONLY OURS: checked.kt:13:1: CLASSIFIER_REDECLARATION
// ONLY JETBRAINS: base.kt:20:1: CONFLICTING_OVERLOADS
// ONLY JETBRAINS: base.kt:21:5: REDECLARATION
// ONLY JETBRAINS: base.kt:22:7: CLASSIFIER_REDECLARATION
// ONLY JETBRAINS: base.kt:23:9: CONFLICTING_OVERLOADS
// OTHER COLUMNS: checked.kt:22:5 checked.kt:23:5 checked.kt:26:6
// FILE: base.kt
package p

open class Base {
    fun <T> some(s: String): T = TODO()
}

interface A {
    fun a(arg: Int) {}
}

interface B {
    fun <T> a(arg: Int) {}
}

open class Bad {
    fun q(x: Int) {}
    fun q(x: Int) {}
}

fun dup(x: Int) {}
val shared = 1
class Twice
private fun priv(x: Int) {}
fun main() {}
// FILE: checked.kt
package p

class Derived : Base() {
    fun some(s: String): Int = 1
}

interface C : A, B

class FromBad : Bad()

fun dup(x: Int) {}
val shared = 2
class Twice
fun priv(x: Int) {}
fun main() {}

class Own {
    fun h(x: Int) {}
    fun h(x: Int) {}
    fun f(x: List<String>) {}
    fun f(x: List<Int>) {}
    class Inner
    class Inner
}

data class Pair2(val a: Int, val b: Int) {
    fun component1(): Int = 0
}

fun top(x: Int) {}
fun top(x: Int) {}
// FILE: other.kt
package r

fun z() {}
fun z() {}

class Y : p.Base() {
    fun some(s: String): Int = 1
}
// CASE: an invoke operator in another fragment
// NAMES: -Xmulti-platform -Xfragments=base,jvm -Xfragment-refines=jvm:base -Xfragment-sources=base:$SRC/decl.kt,jvm:$SRC/use.kt
// OTHER COLUMNS: use.kt:10:10
// FILE: decl.kt
package p

class W {
    operator fun plusAssign(x: Int) {}
    operator fun plus(x: Int) = "s"
}

class WArr {
    operator fun get(i: Int) = W()
    operator fun set(i: Int, w: W) {}
}

class Getter {
    operator fun invoke(i: Int) = 1
}

class A2 {
    val get = Getter()
}

interface I {
    operator fun get(i: Int): Any
}

open class B {
    open operator fun get(i: Int) = "s"
}

open class C : B()

class A3 : C(), I

interface P {
    operator fun plus(i: Int): Any
}

interface Q {
    operator fun plus(i: Int) = "s"
}
// FILE: use.kt
package p

fun f() {
    var w = W()
    w += 1
    val arr = WArr()
    arr[0] += 1
}

operator fun A2.get(i: Int) = 0

fun g() {
    val s: String = A3()[0]
}

fun <T> h(x: T) where T : P, T : Q {
    val s: String = x + 1
}
