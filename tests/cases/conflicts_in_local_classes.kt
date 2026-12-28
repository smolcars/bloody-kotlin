// CASE: members of object expressions and local classes
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// OTHER COLUMNS: Main.kt:10:5 Main.kt:23:5 Main.kt:24:5 Main.kt:30:9 Main.kt:33:15 Main.kt:34:15 Main.kt:7:5 Main.kt:8:5 Main.kt:9:5
interface Base { fun some(s: String): Any = s }
interface J1 { fun a(x: Int) {} }
interface J2 { fun <T> a(x: Int) {} }
fun known(): Any = object {
    fun k(x: Int) {}
    fun k(x: Int) {}
    val p = 1
    val p = 2
    val Int.e get() = 1
    val Int.e get() = 2
    fun Int.x() = 1
    fun Int.x() = 2
    fun <T> g(t: T) {}
    fun <U> g(u: U) {}
    fun l(x: List<Int>) {}
    fun l(x: List<String>) {}
    fun r(): Int = 1
    fun r(): String = ""
}
private fun inferred() = object {
    fun k(x: Int) {}
    fun k(x: Int) {}
    val p = 1
    val p = 2
    fun l(x: List<Int>) {}
    fun l(x: List<String>) {}
}
fun local() {
    class L(val a: Int) {
        val a = 2
        fun k(x: Int) {}
        fun k(x: Int) {}
        inner class N
        inner class N
        inner class M {
            fun k(x: Int) {}
            fun k(x: Int) {}
        }
        constructor(s: String) : this(1)
        constructor(t: String) : this(2)
    }
    class B : Base { fun <T> some(s: String): T = null!! }
    class I : J1, J2
    val o = object : Base { fun <T> some(s: String): T = null!! }
    L(1); B(); I(); o.hashCode()
}
val top = object { fun k() {}; fun k() {} }
class C {
    val f = object { fun k() {}; fun k() {} }
    init { object { fun k() {}; fun k() {} } }
    fun g(x: Any = object { fun k() {}; fun k() {} }) = { object { fun k() {}; fun k() {} } }
}
fun main() {}

// CASE: overloads that a call could tell apart, or not
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// OTHER COLUMNS: Main.kt:38:133 Main.kt:38:145
fun test() {
    val o = object {
        @Deprecated("", level = DeprecationLevel.HIDDEN) fun h(x: Int) {}
        fun h(x: Int) {}
        private fun p(x: Int) {}
        fun p(x: Int) {}
        fun vararg(vararg x: Int) {}
        fun vararg(x: IntArray) {}
        fun x() {}
        val x = 1
        fun getX() = 2
        fun s(x: Int) {}
        suspend fun s(x: Int) {}
        fun q(x: Int?) {}
        fun q(x: Int) {}
        fun d(x: Int = 1) {}
        fun d() {}
        fun <T : Any> b(x: T) {}
        fun <T> b(x: T) {}
        fun <T> c(x: T) where T : CharSequence {}
        fun <T : CharSequence> c(x: T) {}
        inner class N
        fun N() = 1
    }
    class L<T> {
        fun k(x: T) {}
        fun k(x: T) {}
        fun m(x: T) {}
        fun m(x: Int) {}
        inner class I<U> { fun k(x: U, y: T) {}; fun k(x: U, y: T) {} }
    }
    o.x(); L<Int>().hashCode()
}
fun <T> generic(t: T) {
    object { fun k(x: T) {}; fun k(x: T) {}; fun <T> m(x: T) {}; fun m(x: T) {} }
}
inline fun inl(f: () -> Unit) = f()
fun lambda() { inl { object { fun k() {}; fun k() {} } }; run { class A { fun k() {}; fun k() {} }; A() }; listOf(1).map { object { val a = it; val a = it } } }
fun main() {}

// CASE: objects in calls, lambdas and bodies whose type is inferred
// NAMES:
interface I { fun f(): Int }
fun a() = object : I {
    override fun f() = 1
    override fun f() = 2
}
fun b(): I = object : I {
    override fun f() = 1
    override fun f() = 2
}
val c: Any by lazy { object : I { override fun f() = 1; override fun f() = 2 } }
fun <T> d(x: T, y: T) = x
fun e() = d(object { fun k() {}; fun k() {} }, object { fun k() {}; fun k() {} })
fun g() = buildList { add(object { fun k() {}; fun k() {} }) }
class D(x: I) : I by x
val h = D(object : I { override fun f() = 1; override fun f() = 1 })
fun unused() { val x = when { true -> object { fun k() {}; fun k() {} } else -> 1 } }
fun main() {}

// CASE: a local data class's own component1 and copy with the signature of the generated ones
// NAMES:
interface H { operator fun component1(): Int }
fun main() {
    data class D(val a: Int) { fun copy(a: Int) = this }
    data class E(val a: Int) { operator fun component1() = 5 }
    data class F(val a: Int) { @JvmName("component1") fun f() = 1 }
    data class G(override val a: Int) : A(a) { inner class X { fun copy() {}; fun copy() {} } }
}
abstract class A(open val a: Int)
data class T(val a: Int) { @JvmName("component1") fun f() = 1 }
data class U(val a: Int) { @JvmName("copy") fun f(a: Int) = this }

// CASE: calls of a local data class's own component1 and copy beside the generated ones
// NAMES:
fun main() {
    data class D(val a: Int) { operator fun component1(): String = "x"; fun copy(a: Int): String = "y" }
    val (x) = D(1)
    D(2).component1()
    D(3).copy(4)
    D(5).copy()
}

// CASE: what kotlinc allows beside each other in local classes
// PRINTS: D1(a=1) copy2(int): D1, copy(int): D1
// PRINTS: D2(a=1) component1(): String, component1(): int
// PRINTS: D3(a=1) copy(int): D3, copy(int): String
// PRINTS: D4(a=1) c2(): int, component1(): int
// PRINTS: D5(a=1) copy(int): D5, copy(int): Object
// PRINTS: D6(a=1) component1(): String, component1(): int
// PRINTS: z D3(a=1)
// PRINTS: classprop class prop
// PRINTS: override generic override generic
// PRINTS: [1, 2, c, 3, 4, 5, 6] 7 8 9
interface B { fun b(x: Int): String }
abstract class K : B { override fun b(x: Int) = "K" }
interface H { operator fun component1(): Int }
interface G<T> { operator fun component1(): T }
data class A1(val x: Int) : H
data class A2(val x: Int) : G<Int>
data class A3(val x: String, val y: Int) : G<String>
data class A4(val a: Int) { fun component1(x: Int) = x }
fun main() {
    data class D1(val a: Int) { @JvmName("copy2") fun copy(a: Int) = this }
    data class D2(val a: Int) { operator fun component1(): String = "x" }
    data class D3(val a: Int) { fun copy(a: Int): String = "y" }
    data class D4(val a: Int) { @JvmName("c2") operator fun component1() = 5 }
    data class D5(val a: Int) { fun <T> copy(a: Int): T? = null }
    data class D6(private val a: Int) { fun component1() = "z" }
    for (d in listOf(D1(1), D2(1), D3(1), D4(1), D5(1), D6(1))) {
        val methods = d.javaClass.declaredMethods.filter { it.name.startsWith("c") && "$" !in it.name }.sortedWith(compareBy({ it.name != "copy2" }, { it.name }, { it.returnType.simpleName != "D3" && it.returnType.simpleName != "D5" }, { it.returnType.simpleName }))
        println("$d " + methods.joinToString { m -> "${m.name}(${m.parameterTypes.joinToString { it.simpleName }}): ${m.returnType.simpleName}" })
    }
    println(D6(1).component1() + " " + D3(1).copy())

    val o = object { inner class X { fun y() = "class" }; val X = "prop"; fun p() = X().y(); fun q() = X }
    class L(val X: String) { inner class X { override fun toString() = "class" }; fun x() = X() }
    println(o.p() + o.q() + " " + L("prop").x() + " " + L("prop").X)

    class W : B { override fun b(x: Int) = "override"; fun <T> b(x: Int): Any = "generic" }
    val w = object : K() { override fun b(x: Int) = "override"; fun <T> b(x: Int): Any = "generic" }
    println(W().b(1) + " " + W().b<Int>(1) + " " + w.b(1) + " " + w.b<Int>(1))

    data class C1(val x: Int) : H
    data class C2(val x: Int) : G<Int>
    val (a) = A1(1); val (b) = A2(2); val (c, d) = A3("c", 3); val (e) = C1(4); val (f) = C2(5); val (g) = A4(6)
    val h: H = C1(7); val i: G<Int> = C2(8)
    println("${listOf(a, b, c, d, e, f, g)} ${h.component1()} ${i.component1()} ${A4(1).component1(9)}")
}

// CASE: an object in a builder whose declaration is being inferred
// NAMES:
fun a() = buildList { add(object { fun k() {}; fun k() {}; val me = this@buildList }) }
val b = buildList { add(object { fun k() {}; fun k() {}; val me = this@buildList; inner class I { fun k() {}; fun k() {} } }) }
val c by lazy { buildList { add(object { fun k() {}; fun k() {}; val me = this@buildList }) } }
fun d(): Any = buildList { add(object { fun k() {}; fun k() {}; val me = this@buildList }) }
fun main() {}
