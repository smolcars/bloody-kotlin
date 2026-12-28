// CASE: object expressions of the class that they are in
open class A(val n: String) {
    fun f() = object : A("f of $n") {}
    fun g() = f().n
    val p get() = object : A("p of $n") { fun more() = n }
    fun h() = object : A("h of $n") { fun more() = "more: $n" }.more()
}
open class Copied(val n: Int) {
    open fun copy() = object : Copied(n + 1) { override fun copy(): Copied = this }
    open val next get() = object : Copied(n + 1) { override val next: Copied = this }
    open infix fun plus(o: Int) = object : Copied(n + o) { override fun plus(o: Int) = n * o; val sum = this plus 3 }.sum
}
interface I {
    fun other() = object : I { override fun name() = "other of " + this@I.name() }
    fun twice() = other().other().name()
    fun name() = "I"
}
abstract class Node<T>(val value: T) {
    abstract fun next(): Node<T>?
    fun with(t: T) = object : Node<T>(t) { override fun next() = this@Node }
    fun all() = generateSequence(this) { it.next() }.map { it.value }.toList()
}
fun main() {
    println(A("a").f().n)
    println(A("a").g())
    println(A("a").p.n)
    println(A("a").h())
    println(object : I {}.twice())
    println(object : Node<Int>(1) { override fun next(): Node<Int>? = null }.with(2).with(3).all())
    open class L(val n: Int) { fun f() = object : L(n + 1) {}; fun g() = f().f().n }
    println(L(1).g())
    println(Copied(1).copy().copy().n)
    println(Copied(1).next.next.n)
    println(Copied(1) plus 4)
}

// CASE: clashes in object expressions and local classes
// NAMES:
open class A {
    fun getX() = 1
    fun f() = object : A() { val x = 1 }
    fun g() = object : A() {
        fun h(l: List<Int>) {}
        fun h(l: List<String>) {}
        inner class In { fun i(l: List<Int>) {}; fun i(l: List<String>) {} }
    }
}
fun k() {
    class L { fun getY() = 1; val y = 1 }
    val o = object : A() { fun getZ() = 1; val z get() = "" }
    run { object : A() { val x = 1 } }
}
val p = object : A() { val x = 1 }
val q by lazy { object : A() { val x = 1 } }
fun <T> any(t: T) = 1
fun <T> any(t: () -> T) = 2
val r = any { object : A() { val x = 1 } }
fun main() {}

// CASE: object expressions that inherit what they can't
// NAMES:
// OTHER COLUMNS: Main.kt:10:66 Main.kt:5:37 Main.kt:6:5 Main.kt:7:52 Main.kt:8:58
interface I { fun f(): Int = 1; val p: Int get() = 1; fun d() = 1 }
abstract class A {
    abstract fun a(): Int
    fun f() = object : A() {}
    val p = object : A() { override fun a() = "" }
    fun g() = object : A(), I { override fun a() = 1 }
    fun h() = object : A() { override fun a() = 1; fun h() = 2; inner class In : A(), I }
    fun k() = run { object : A() { override fun a() = 1; val p = 1 } }
    fun l() = { class L : A(), I; L() }
    open fun o() = object : A() { override fun a() = 1; override fun o() = 1 }
}
fun main() {}

// CASE: inherited properties of different types with several implementations
// NAMES:
// OTHER COLUMNS: Main.kt:14:1
interface I { val p: Int get() = 1 }
interface J { val p: String get() = "" }
interface K { val p: Any get() = 1 }
interface V { var p: Any get() = 1; set(v) {} }
abstract class A { val p = "" }
class C1 : A(), I
class C2 : A(), K
class C3 : I, J
class C4 : I, K
class C5 : K, V
class C6 : I, V
abstract class C7 : A(), I
interface C8 : I, J
val o = object : A(), I {}
fun main() {}

// CASE: protected and infix members that an object overrides
// NAMES:
abstract class B {
    protected abstract val x: Int
    protected abstract fun y(): Int
    abstract infix fun z(o: Int): Int
    private fun f() = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o; val s = this z 3 }
    fun g() = f().x + f().y() + f().s
    fun h() = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o }.run { x + y() + (this z 2) }
    fun i() = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o }.x
    fun j() = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o }.y()
}
private val o = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o }
val p = o.x
val q = o.y()
val r = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o }.x
fun main() {}

// CASE: an object expression of a class in another file
// FILE: Main.kt
fun name() = Shape("a").bigger().n
fun main() {
    println(name())
    println(Shape("b").both().n)
}
// FILE: Shape.kt
open class Shape(val n: String) {
    open fun bigger() = object : Shape("big $n") { override fun bigger(): Shape = this }
    fun both() = object : Shape(name() + bigger().n) {}
}

// CASE: inherited properties of different types with one implementation or none
// NAMES:
open class A { val p = "" }
interface I { val p: Int get() = 1 }
interface J { val p: Int }
class C : A(), I, J
interface K { val p: Any get() = 1 }
class D : K, J
interface L { val p: String get() = "" }
enum class E : I, L { X }
interface V { var p: Any get() = 1; set(v) {} }
class F : I, L, V
class G : V, I, L
interface M : K, J
interface W { var p: Any }
class N : K, W
class O : I, W
class Q : A(), J
class R : A(), W
interface S { val p: String }
class T : J, S
class U : A(), J, W
class X : A(), W, J
fun main() {}

// CASE: a getter in Java between a protected property and its override in an object
fun main() { println(K().x()) }
class K : J() { fun x() = object : J() { override val x = 1; fun more() = x + 1 }.x + object : J() { override val x = 1; fun more() = x + 1 }.more() }
// FILE: B.kt
abstract class B { protected abstract val x: Int; fun o() = object : J() { override val x = 3 }.x }
// FILE: J.java
public class J extends B { @Override public int getX() { return 5; } }

// CASE: numbers that the properties of an object return
open class C(val n: Int) {
    open val next get() = object : C(n + 1) { override val next = n * 2 }.next
    open val s: Int? get() = object : C(n + 1) { override val s = n * 2 }.s
    open val Int.e: Any get() = object : C(n + 1) { override val Int.e get() = n * 2; fun g() = 1.e }.g()
    fun e() = 1.e
}
abstract class Holder<T> {
    abstract val value: T
    fun twice() = object : Holder<Int>() { override val value = 4 }
    val first get() = object : Holder<Int>() { override val value = 5 }.value
}
fun main() {
    println(C(1).next)
    println(C(1).s)
    println(C(1).e())
    val h: Holder<String> = object : Holder<String>() { override val value = "x" }
    val t: Holder<Int> = h.twice()
    println(t.value)
    println(h.first)
}

// CASE: objects in the lambda of a builder
interface Src { fun get(): List<Int> }
fun f() = buildList {
    val o = object : Src { override fun get() = listOf(first()) }
    add(1)
    addAll(o.get())
}
fun g() {
    val l = buildList {
        val o = object : Src { override fun get() = listOf(first()) }
        add(1)
        addAll(o.get())
    }
    println(l)
}
fun main() {
    println(f())
    g()
}

// CASE: enum classes that inherit several implementations
interface I { val p: Int get() = 1; fun f() = 1 }
interface M { val p: Int get() = 2; fun f() = 3 }
interface L { val p: String get() = "L"; fun f() = 2 }
enum class E : I, M { X }
enum class F : I, M { X { override val p = 3; override fun f() = 4 }, Y { override val p = 5; override fun f() = 6 } }
enum class G : I, L { X }
fun main() {
    println(F.X.p + F.Y.f())
    val i: I = F.Y
    println(i.f())
    println(E.X.p + (E.X as I).f())
    // kotlinc's `getP` of `L` in `G` fails with a ClassCastException.
    println((G.X as I).p)
}

// CASE: overrides in the lambda of a builder that need the types of its variables
interface Src { fun get(): List<Int> }
interface G<T> { fun get(): T; val x: T; val T.y: T get() = this }
fun main() {
    println(buildList {
        val o = object : Src { override fun get() = listOf(first()) }
        add(1)
        addAll(o.get())
        class L : Src { override fun get() = listOf(last() + 1) }
        addAll(L().get())
        val s: Src = L()
        addAll(s.get())
    })
    println(buildList {
        val o = object : G<Int> { override fun get() = first(); override val x get() = last(); fun z() = 1.y }
        add(1)
        val g: G<Int> = o
        add(o.get() + o.x + g.get() + g.x + o.z())
    })
}

// CASE: overrides in the lambda of a builder whose variable nothing infers
// NAMES:
// OTHER COLUMNS: Main.kt:6:19 Main.kt:8:22 Main.kt:9:22
class Target
class Buildee<TV>
interface Source { fun produce(): Buildee<Target>; val p: Buildee<Target> }
fun <PTV> build(f: Buildee<PTV>.() -> Unit): Buildee<PTV> = Buildee<PTV>().apply(f)
fun f() {
    val b = build {
        object : Source {
            override fun produce() = this@build
            override val p = this@build
        }
    }
}
fun main() {}

// CASE: objects whose type a file before theirs infers
// NAMES:
// OTHER COLUMNS: a.kt:10:18 a.kt:14:22 a.kt:6:18 a.kt:7:18
// FILE: b.kt
fun first() = A().f()
fun second() = A().v.g()
fun third() = A().l().g()
fun fourth() = top()
fun main() {}
// FILE: a.kt
open class A {
    open val p: Any = 1
    open fun g(): Int = 1
    fun f() = object : A() {
        override val p: String get() = "x"
        override fun g(): String = "x"
        override fun missing() {}
    }
    val v get() = object : A() {
        override fun g(): Long = 1
    }
    fun l() = run {
        class L : A() {
            override fun g(): String = ""
        }
        L()
    }
}
interface I { fun a() }
fun top() = object : I {}

// CASE: objects whose type a file after theirs reads
// NAMES:
// OTHER COLUMNS: a.kt:10:18 a.kt:14:22 a.kt:6:18 a.kt:7:18
// FILE: a.kt
open class A {
    open val p: Any = 1
    open fun g(): Int = 1
    fun f() = object : A() {
        override val p: String get() = "x"
        override fun g(): String = "x"
        override fun missing() {}
    }
    val v get() = object : A() {
        override fun g(): Long = 1
    }
    fun l() = run {
        class L : A() {
            override fun g(): String = ""
        }
        L()
    }
}
interface I { fun a() }
fun top() = object : I {}
// FILE: b.kt
fun first() = A().f()
fun second() = A().v.g()
fun third() = A().l().g()
fun fourth() = top()
fun main() {}

// CASE: overrides whose types have unknown arguments
// NAMES:
// OTHER COLUMNS: Main.kt:10:14 Main.kt:11:14 Main.kt:13:14 Main.kt:14:14 Main.kt:15:14
interface A<T> {
    fun f(): List<Int>
    fun g(): List<Any?>
    fun h(): List<*>
    fun j(): Collection<T>
    fun k(): List<Missing>
    val p: List<Int>
}
class B : A<String> {
    override fun f(): List<Missing> = null!!
    override fun g(): List<Missing> = null!!
    override fun h(): List<Missing> = null!!
    override fun j(): List<Missing> = null!!
    override fun k(): List<Missing> = null!!
    override val p: List<Missing> = null!!
}
abstract class C {
    fun f(): List<Missing> = null!!
    fun g(): Missing = null!!
    val p: List<Missing> get() = null!!
}
interface D {
    fun f(): List<Int>
    fun g(): Int
    val p: List<Int>
}
class E : C(), D
fun main() {}

// CASE: overrides in the lambda of a builder that don't fit
// NAMES:
// OTHER COLUMNS: Main.kt:10:41 Main.kt:15:34 Main.kt:26:37 Main.kt:5:41
interface Src { fun get(): List<Int> }
interface Sup { val x: List<String>; fun g(x: Int): Any }
fun g() {
    buildList {
        val o = object : Src { override fun get() = listOf(first()) }
        add("")
        o.get()
    }
    buildList {
        val o = object : Sup { override val x = listOf(first()); override fun g(x: Int) = first() }
        add(1)
        o.x
    }
    buildList {
        class L : Src { override fun get() = listOf(first()) }
        add("")
        L().get()
    }
    buildList {
        val o = object : Src { override fun get() = this@buildList }
        add(1)
        o.get()
    }
}
fun h() = buildList {
    val o = object : Src { override fun get() = listOf(first()) }
    add("")
    o.get()
}
fun main() {}
