// CASE: a static function of an enum's companion named as valueOf
// NAMES:
enum class F { A; companion object { @JvmStatic @JvmName("valueOf") fun x(s: String): F = A } }

// CASE: a static function of an enum's companion named as values
// NAMES:
enum class F { A; companion object { @JvmStatic fun values(): Array<F> = arrayOf() } }

// CASE: a static getter of an enum's companion named as that of the entries
// NAMES:
enum class F { A; companion object { @JvmStatic @JvmName("getEntries") fun x(): kotlin.enums.EnumEntries<F> = entries } }

// CASE: a static function of a data class's companion named as its default copy
// NAMES:
data class K(val x: Int) { companion object { @JvmStatic @JvmName("copy\$default") fun y(k: K, x: Int, i: Int, o: Any?): K = k } }

// CASE: a static function of a companion named as a member
// NAMES:
class K { fun f(x: Int) = 1
    companion object { @JvmStatic fun f(x: Int) = 2 } }

// CASE: a static function of a companion named as a delegated member
// NAMES:
interface I { fun a(): Int; val b: Int }
class D(i: I) : I by i { companion object { @JvmStatic fun a() = 1; @JvmStatic fun getB() = 2 } }

// CASE: a static function of a companion named as a component
// NAMES:
data class K(val x: Int) { companion object { @JvmStatic fun component1() = 1; @JvmStatic fun copy(x: Int) = K(x); @JvmStatic fun getX() = 2 } }

// CASE: a static function with defaults of a companion beside a member with defaults
// NAMES:
class K { fun f(x: Int = 1) = 1
    companion object { @JvmStatic @JvmName("f\$default") fun g(k: K, x: Int, i: Int, o: Any?) = 2 } }

// CASE: private static functions of a companion and members
// NAMES:
class K { fun f() = 1
    companion object { @JvmStatic private fun f() = 2; fun g() = f() } }

// CASE: a static property of a companion and a member with its name
// NAMES:
class K { val x = 1
    companion object { @JvmStatic val x = 2 } }

// CASE: a property with only a static getter
// NAMES:
class K { fun getX() = 1; fun setX(v: Int) {}
    companion object { @get:JvmStatic var x = 2 } }

// CASE: a property with only a static setter
// NAMES:
class K { fun getX() = 1; fun setX(v: Int) {}
    companion object { @set:JvmStatic var x = 2 } }

// CASE: a static extension property of a companion
// NAMES:
class K { fun getX(s: String) = 1
    companion object { @JvmStatic val String.x get() = 2 } }

// CASE: a static function of an interface's companion
// NAMES:
interface K { fun f() = 1
    companion object { @JvmStatic fun f() = 2 } }

// CASE: a static function of a companion and an abstract member
// NAMES:
abstract class K { abstract fun f(): Int
    companion object { @JvmStatic fun f() = 2 } }

// CASE: a static function of a companion and an override
// NAMES:
open class A { open fun f() = 1 }
class K : A() { override fun f() = 1
    companion object { @JvmStatic fun f() = 2 } }

// CASE: a static function of a companion and an inherited one
// NAMES:
open class A { open fun f() = 1 }
class K : A() { companion object { @JvmStatic fun f() = 2 } }

// CASE: a static function of a companion and private members
// NAMES:
class K { private fun f() = 1; private val x = 1
    fun g() = f() + x
    companion object { @JvmStatic fun f() = 2; @JvmStatic fun getX() = 3 } }

// CASE: overloads of a static function of a companion
// NAMES:
class K { fun f(x: Int) = x
    companion object { @JvmStatic @JvmOverloads fun f(x: Int, y: Int = 1) = 2 } }

// CASE: the default methods of a static function and of a member
class K { fun f(x: Int = 1) = 1
    companion object { @JvmStatic fun f(k: K, x: Int = 1) = 2 } }
fun main() { println(K.f(K()) + K().f()) }

// CASE: two clashes at one place
// NAMES:
class K(val x: Int, val y: Int) { fun f() = 1
    companion object { @JvmStatic fun f() = 2; @JvmStatic fun getX() = 2; @JvmStatic fun getY() = 2 } }

// CASE: two clashes of what an enum has
// NAMES:
enum class F { A; @JvmName("getEntries") fun e(): kotlin.enums.EnumEntries<F> = entries
    companion object { @JvmStatic fun values(): Array<F> = arrayOf(); @JvmStatic @JvmName("valueOf") fun x(s: String): F = A } }

// CASE: a member of an enum named as the getter of its entries
// NAMES:
enum class F { A; fun getEntries(): kotlin.enums.EnumEntries<F> = entries }

// CASE: static functions of a companion that have other types
class K { fun f(x: Int) = 1; val y = 1
    companion object { @JvmStatic fun f(x: Long) = 2; @JvmStatic fun f(x: Int): Any = 3; @JvmStatic val y = 2L; @JvmStatic fun g() = 4; @JvmField val z = 1 } }
fun main() { println("${K().f(1)} ${K.f(1L)} ${K.f(1)} ${K.y} ${K.g()} ${K.z}") }

// CASE: an internal static function of a companion and an internal member
// NAMES:
class K { internal fun f() = 1; internal val x = 1
    companion object { @JvmStatic internal fun f() = 2; @JvmStatic internal val x = 2 } }

// CASE: a suspending static function of a companion
// NAMES:
class K { suspend fun f() = 1
    companion object { @JvmStatic suspend fun f() = 2 } }

// CASE: a function of an object in a class
class K { fun f() = 1; object O { @JvmStatic fun f() = 2 } }
fun main() { println(K.O.f()) }

// CASE: a static function of an annotation's companion
// NAMES:
annotation class K(val x: Int) { companion object { @JvmStatic fun x() = 2 } }

// CASE: a protected static function of a companion
// NAMES:
open class K { fun f() = 1
    companion object { @JvmStatic protected fun f() = 2 } }

// CASE: static accessors of a companion and inherited ones
// NAMES:
open class A { open val x = 1; open var y = 1; open fun f(x: Int) = 1 }
class K : A() { companion object {
    @JvmStatic val x = 2
    @JvmStatic var y = 2
    @JvmStatic @JvmOverloads fun f(x: Int, y: Int = 1) = 2
} }
interface I { fun g() = 1; val z: Int get() = 1 }
class L : I { companion object { @JvmStatic fun g() = 2; @JvmStatic val z = 2 } }

// CASE: static functions of the companions of a class and of its superclass
open class A { private fun h() = 0; companion object { @JvmStatic fun f() = 1; @JvmStatic val x = 1; @JvmStatic fun g(x: Int = 1) = x } }
class K : A() { companion object { @JvmStatic fun f() = 2; @JvmStatic val x = 2; @JvmStatic fun g(x: Int = 2) = x; @JvmStatic fun h() = 3 } }
fun main() { println("${A.f()} ${A.x} ${A.g()} ${K.f()} ${K.x} ${K.g()} ${K.h()}") }

// CASE: static functions of the companion of a value class
interface I { fun g(): Int }
@JvmInline value class V(val x: Int) : I {
    fun f() = 1
    override fun g() = 2
    companion object { @JvmStatic fun f() = 3; @JvmStatic fun getZ() = 4 }
}
fun main() { println("${V(1).f()} ${V.f()} ${V.getZ()} ${V(1).g()} ${(V(1) as I).g()}") }

// CASE: a static function of the companion of a value class and an override
// NAMES:
interface I { fun g(): Int; val y: Int }
@JvmInline value class V(val x: Int) : I {
    override fun g() = 2
    override val y get() = 2
    companion object { @JvmStatic fun g() = 3; @JvmStatic val y = 3; @JvmStatic fun hashCode(x: Int) = 1 }
}

// CASE: single static accessors of a companion
class K { companion object {
    @get:JvmStatic var a = 1
    @set:JvmStatic var b = 1
    @get:JvmStatic var String.c get() = 1; set(v) {}
    @set:JvmStatic var String.d get() = 1; set(v) {}
    @JvmStatic private var e = 1
    @JvmStatic private fun f() = e
    fun g() = f()
} }
fun main() {
    println(K.g())
    K::class.java.declaredMethods.map { "${it.name} ${it.parameterCount}" }.sorted().forEach(::println)
}

// CASE: members of value classes that have one signature
// NAMES:
interface I { fun g(): Int; val y: Int; fun d(x: Int = 1) = x }
@JvmInline value class A(val x: Int) { fun getX() = 2 }
@JvmInline value class B(val x: Int) { fun f(a: List<Int>) = 1; fun f(a: List<String>) = 2 }
@JvmInline value class C(val x: Int) { companion object { @JvmStatic fun getX() = 2 } }
@JvmInline value class E(private val x: Int) { companion object { @JvmStatic fun getX() = 2 } }
@JvmInline value class F(val x: Int) : I {
    override fun g() = 1
    override val y get() = 2
    companion object { @JvmStatic fun g() = 2; @JvmStatic val y = 3; @JvmStatic fun d(x: Int) = 3 }
}
@JvmInline value class G(val x: Int) { fun f() = 1; val z get() = 1; companion object { @JvmStatic fun f() = 2; @JvmStatic val z = 3 } }
@JvmInline value class H(val x: Int) { val f: Int get() = 1; fun getF() = 1 }
@JvmInline value class J(val x: Int) { companion object { @JvmStatic fun f(a: List<Int>) = 1; @JvmStatic fun f(a: List<String>) = 2 } }
@JvmInline value class K(val x: Int) { fun f() = 1; companion object { @JvmStatic @JvmName("f-impl") fun f(x: Int) = 2 } }
@JvmInline value class N(val x: String) : Comparable<N> {
    override fun compareTo(other: N) = 1
    companion object { @JvmStatic fun compareTo(o: Any?) = 1; @JvmStatic fun compareTo(o: String) = 1 }
}
interface P<T> { fun p(t: T): Int }
@JvmInline value class Q(val x: String) : P<String> {
    override fun p(t: String) = 1
    companion object { @JvmStatic fun p(o: Any?) = 1; @JvmStatic fun p(o: String) = 1 }
}

// CASE: places of overrides in a value class
// NAMES:
interface I { val y: A; var w: Int; fun k(): Int; val u: Int; val String.v: Int }
@JvmInline value class A(val x: Int)
@JvmInline value class B(val x: Int) {
    public fun f(a: List<Int>) = 1
    @Suppress("x") public fun f(a: List<String>) = 2
    public val z: Int get() = 1
    public fun getZ() = 1
}
@JvmInline value class C(val x: Int) : I {
    @Suppress("x") override val y get() = A(1)
    override var w: Int
        public get() = 1
        set(v) {}
    public override fun k() = 1
    override val u: Int
        @Suppress("x") get() = 1
    override val String.v: Int
        @Suppress("x") get() = 1
    companion object {
        @JvmStatic @Suppress("x") public fun k() = 2
        @JvmStatic public var w: Int = 1
        @JvmStatic @Suppress("x") public val u get() = 1
        @JvmStatic fun getV(s: String) = 1
    }
}

// CASE: static copies of the companion of a value class that have other signatures
interface I { fun g(o: A): Int; val y: A; var w: Int; fun k(): Int; val u: Int }
@JvmInline value class A(val x: Int)
@JvmInline value class C(val x: Int) : I {
    override fun g(o: A) = 1
    override val y get() = A(1)
    override var w: Int get() = 1; set(v) {}
    override fun k() = 1
    override val u: Int get() = 1
    companion object {
        @JvmStatic fun g(o: A) = 2L
        @JvmStatic fun g(o: Int) = 2
        @JvmStatic fun k(x: Int) = 2
        @JvmStatic fun getY() = 2
        @JvmStatic val w = 5L
    }
}
@JvmInline value class G(private val x: Int) { companion object { @JvmStatic fun getX() = 2 } }
fun main() {
    val i: I = C(1)
    println("${C.g(A(1))} ${C.g(1)} ${C.k(1)} ${C.getY()} ${C.w} ${G.getX()} ${i.w + i.k() + i.u + i.g(A(1)) + i.y.x}")
}

// CASE: static copies of a companion and inherited methods
// NAMES:
// FILE: J.java
public class J { public int getA() { return 1; } public int getB() { return 1; } public int getC() { return 1; } public void setC(int c) {} public static int d() { return 1; } }
// FILE: Main.kt
open class A {
    open val x = 1; open var y = 1; open fun f(x: Int) = 1; open fun getU() = 1; open fun setV(a: Int) {}
    private fun getP() = 1; private val q = 1; val fin = 1; open fun k() = 1
}
class K1 : A() { companion object { @JvmStatic val x = 2 } }
class K2 : A() { companion object { @JvmStatic var x = 2 } }
class K3 : A() { companion object { @JvmStatic var y = 2 } }
class K4 : A() { companion object { @JvmStatic val y = 2 } }
class K5 : A() { companion object { @JvmStatic @JvmOverloads fun f(x: Int, y: Int = 1) = 2 } }
class K6 : A() { companion object { @JvmStatic val u = 2 } }
class K7 : A() { companion object { @JvmStatic var u = 2 } }
class K8 : A() { companion object { @JvmStatic var v = 2 } }
class K9 : A() { companion object { @JvmStatic val p = 2; @JvmStatic val q = 1 } }
class K10 : A() { companion object { @JvmStatic val fin = 2 } }
class K11 : A() { companion object { @JvmStatic fun getX() = 2; @JvmStatic fun setY(a: Int) {} } }
class K12 : A() { companion object { @JvmStatic val x get() = 2; @JvmStatic var y get() = 2; set(v) {} } }
class K13 : A() { companion object { @JvmStatic @get:JvmName("k") val z = 2; @JvmStatic val s @JvmName("getU") get() = 2 } }
class K14 : A() { companion object { @JvmStatic val String.x get() = 2; @JvmStatic val String.u get() = 2 } }
interface I { val x: Int get() = 1; var y: Int; fun getU() = 1; fun h(s: String) = 1; fun k(): Int }
abstract class L1 : I { companion object { @JvmStatic val x = 2; @JvmStatic val u = 2; @JvmStatic var y = 1 } }
abstract class L2 : I { companion object { @JvmStatic fun getX() = 2; @JvmStatic val String.h @JvmName("h") get() = 2; @JvmStatic fun k() = 1 } }
interface M : I { companion object { @JvmStatic fun k() = 1; @JvmStatic val y = 1; @JvmStatic val u = 1 } }
class W : J() { companion object { @JvmStatic val a = 1; @JvmStatic fun getB() = 1; @JvmStatic var c = 1; @JvmStatic fun d() = 1 } }

// CASE: static copies of a companion and methods of a library's classes
// NAMES:
open class Z(message: String) : Exception(message) {
    companion object { @JvmStatic val message = "a"; @JvmStatic fun getCause() = 1; @JvmStatic val localizedMessage = "a" }
}
class Y : AbstractList<String>() {
    override val size get() = 0
    override fun get(index: Int) = ""
    companion object { @JvmStatic val empty @JvmName("isEmpty") get() = true }
}
class T : Thread() {
    companion object {
        @JvmStatic fun currentThread(): Thread = Thread()
        @JvmStatic fun run() {}
        @JvmStatic val name = "a"
        @JvmStatic fun start(x: Int) {}
        @JvmStatic fun exit() {}
        @JvmStatic fun clone(): Any = 1
    }
}
class R : java.util.ArrayList<String>() { companion object { @JvmStatic fun removeRange(a: Int, b: Int) {}; @JvmStatic fun grow(a: Int): Array<Any> = arrayOf() } }
abstract class Q : kotlin.random.Random() { companion object { @JvmStatic fun nextInt() = 1; @JvmStatic fun nextInt(a: Int) = 1; @JvmStatic fun access() = 1 } }
class C : Comparator<String> by Comparator({ a, b -> 1 }) {
    companion object {
        @JvmStatic fun reversed(): Comparator<String> = TODO()
        @JvmStatic fun compare(a: Any?, b: Any?) = 1
        @JvmStatic fun naturalOrder(): Comparator<String> = TODO()
    }
}

// CASE: static copies of a companion named as the protected methods of Java's Object
class K { fun i() = 1; companion object { var n = 0; @JvmStatic fun finalize() { n++ }; @JvmStatic fun clone(): Any = "cl" } }
fun main() { K.finalize(); println(K.n); println(K.clone()); println(K().i()) }

// CASE: clashes of both accessors of a property
// NAMES:
class A { var x = 1; fun getX() = 1; fun setX(v: Int) {} }
class B(var x: Int) { fun getX() = 1; fun setX(v: Int) {} }
class C { var x: Int get() = 1; set(v) {}; fun getX() = 1; fun setX(v: Int) {} }
class D { lateinit var x: String; companion object { @JvmStatic fun getX() = "a"; @JvmStatic fun setX(s: String) {} } }
class E { var x by lazy { 1 }; fun getX() = 1; companion object { @JvmStatic val y by lazy { 1 } }; fun getY() = 1 }
operator fun <T> Lazy<T>.setValue(a: Any?, b: Any?, c: T) {}

// CASE: static copies of both accessors of a property
// NAMES:
class A { var w = 1; companion object { @JvmStatic var w = 1 } }
class B { fun getW() = 1; fun setW(x: Int) {}; companion object { @JvmStatic var w = 1 } }
class C { fun getW() = 1; fun setW(x: Int) {}; companion object { @JvmStatic var w: Int get() = 1; set(v) {} } }
class D { fun getW() = 1; fun setW(x: Int) {}; companion object { @get:JvmStatic @set:JvmStatic var w: Int = 1 } }
class E { fun setW(x: String) {}; companion object { @JvmStatic lateinit var w: String } }
object O { fun getW() = 1; fun setW(x: Int) {}; @JvmStatic var w = 1 }
