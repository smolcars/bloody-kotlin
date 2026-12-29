// CASE: of the module
// REJECT: using non-JVM static members protected in the superclass companion
// FILE: a/Lib.kt
package a
open class VeryBase { protected fun inherited() = "i"; protected val inherited = "p"; protected fun String.inheritedExtension() = 1 }
open class Base {
    companion object : VeryBase() {
        protected val z = "z"
        protected var v = 3
        protected fun g(n: Int = 4) = "g$n"
        protected lateinit var late: String
        protected fun String.ext() = this
        protected var String.extProp: Int get() = 1; set(value) {}
        protected const val C = "c"
        @JvmField protected val f = "f"
        var half = 1
            protected set
        @JvmStatic var halfStatic = 1
            protected set
        @JvmStatic protected fun ok() = "ok"
        protected operator fun String.not() = this
        protected operator fun invoke() = 1
        @get:JvmStatic protected var getStatic = 1
        protected var getOnly = 1
            @JvmStatic get
    }
}
open class Gen<T> { companion object { protected val z = "z"; protected fun g() = "g" } }
// FILE: Main.kt
import a.*
class Sub : Base() {
    fun r1() = z
    fun r2() = Base.z
    fun r3() = Base.Companion.z
    fun w1() { v = 1 }
    fun w2() { v += 1 }
    fun w3() { v++ }
    fun w4() { Base.v = 1 }
    fun w5() { Base.v += 1 }
    fun w6() { Base.v++ }
    fun w7() { late = "" }
    fun f1() = g()
    fun f2() = Base.g(1)
    fun f3() = Base.Companion.g()
    fun e1() = "".ext()
    fun e2() = "".extProp
    fun e3() { "".extProp = 1 }
    fun e4() { "".extProp += 1 }
    fun c1() = C + f + ok() + Base.C + Base.f + Base.ok()
    fun h1() { half = 1 }
    fun h2() { half += 1 }
    fun h3() { Base.half = 1 }
    fun h4() = half + halfStatic
    fun h5() { halfStatic = 2; halfStatic++; Base.halfStatic = 3 }
    fun i1() = inherited()
    fun i2() = inherited
    fun i4() = "".inheritedExtension()
    fun i3() = Base.inherited()
    fun n1() = !""
    fun l1() = { z + g() }
    fun p1() = ::z
    fun p2() = ::g
    fun p3() = Base.Companion::z
    fun p4() = Base.Companion::ok
    fun g1() = getStatic
    fun g2() { getStatic = 2 }
    fun g3() = getOnly
    class Nested { fun a() = z + g() }
    companion object { fun a() = z + g() }
}
class SubGen : Gen<Int>() { fun a() = z + g() }
fun main() {}
// CASE: of a library
// REJECT: using non-JVM static members protected in the superclass companion
// FILE: lib/Lib.kt
package lib
open class VeryBase { protected fun inherited() = "i"; protected val inherited = "p"; protected fun String.inheritedExtension() = 1 }
open class Base {
    companion object : VeryBase() {
        protected val z = "z"
        protected var v = 3
        protected fun g(n: Int = 4) = "g$n"
        protected lateinit var late: String
        protected fun String.ext() = this
        protected var String.extProp: Int get() = 1; set(value) {}
        protected const val C = "c"
        @JvmField protected val f = "f"
        var half = 1
            protected set
        @JvmStatic var halfStatic = 1
            protected set
        @JvmStatic protected fun ok() = "ok"
        protected operator fun String.not() = this
        protected operator fun invoke() = 1
        @get:JvmStatic protected var getStatic = 1
        protected var getOnly = 1
            @JvmStatic get
    }
}
open class Gen<T> { companion object { protected val z = "z"; protected fun g() = "g" } }
// FILE: Main.kt
import lib.*
class Sub : Base() {
    fun r1() = z
    fun r2() = Base.z
    fun r3() = Base.Companion.z
    fun w1() { v = 1 }
    fun w2() { v += 1 }
    fun w3() { v++ }
    fun w4() { Base.v = 1 }
    fun w5() { Base.v += 1 }
    fun w6() { Base.v++ }
    fun w7() { late = "" }
    fun f1() = g()
    fun f2() = Base.g(1)
    fun f3() = Base.Companion.g()
    fun e1() = "".ext()
    fun e2() = "".extProp
    fun e3() { "".extProp = 1 }
    fun e4() { "".extProp += 1 }
    fun c1() = C + f + ok() + Base.C + Base.f + Base.ok()
    fun h1() { half = 1 }
    fun h2() { half += 1 }
    fun h3() { Base.half = 1 }
    fun h4() = half + halfStatic
    fun h5() { halfStatic = 2; halfStatic++; Base.halfStatic = 3 }
    fun i1() = inherited()
    fun i2() = inherited
    fun i4() = "".inheritedExtension()
    fun i3() = Base.inherited()
    fun n1() = !""
    fun l1() = { z + g() }
    fun p1() = ::z
    fun p2() = ::g
    fun p3() = Base.Companion::z
    fun p4() = Base.Companion::ok
    fun g1() = getStatic
    fun g2() { getStatic = 2 }
    fun g3() = getOnly
    class Nested { fun a() = z + g() }
    companion object { fun a() = z + g() }
}
class SubGen : Gen<Int>() { fun a() = z + g() }
fun main() {}
// CASE: within the class and its companion
// NAMES:
open class VeryBase { protected fun inherited() = "i"; protected val inheritedValue = "p" }
open class Base {
    companion object : VeryBase() {
        protected var v = 3
        protected fun g(n: Int = 4) = "g$n"
        protected fun String.ext() = this
        fun own() = g() + "e".ext() + v++ + inherited() + inheritedValue
        object Inside { fun all() = g() + v }
    }
    fun direct(): String { v += 1; return g() + "f".ext() + v + { g(1) }() }
    class Nested { fun all() = g(2) + v }
}
class Other { companion object : VeryBase() { fun all() = inherited() + inheritedValue } }
fun main() = println(Base.own() + Base().direct() + Base.Nested().all() + Base.Companion.Inside.all() + Other.all())
// CASE: operators that aren't written
// NAMES:
import kotlin.reflect.KProperty
open class VeryBase {
    protected operator fun String.getValue(t: Any?, p: KProperty<*>) = 1
    protected operator fun String.setValue(t: Any?, p: KProperty<*>, i: Int) {}
    protected operator fun iterator() = listOf(1).iterator()
    protected operator fun Int.iterator() = listOf(1).iterator()
    protected operator fun Int.component1() = 1
}
open class Base { companion object : VeryBase() }
class Sub : Base() {
    fun a(): Int { val x by ""; return x }
    fun b() { var x by ""; x = 1 }
    fun c() { for (e in Base) println(e) }
    fun d() { for (e in 1) println(e) }
    fun e() { val (a) = 1 }
    val p by ""
    var q by ""
}
fun main() {}
// CASE: operators
// NAMES:
open class VeryBase {
    protected operator fun invoke(s: String) = s
    protected operator fun get(i: Int) = i
    protected operator fun set(i: Int, j: Int) {}
    protected operator fun plus(i: Int) = i
    protected operator fun contains(i: Int) = true
    protected operator fun compareTo(i: Int) = i
    protected operator fun unaryMinus() = 1
    protected infix fun infix(i: Int) = i
}
open class Assigned { protected operator fun plusAssign(i: Int) {} }
open class Base { companion object : VeryBase() }
open class Other { companion object : Assigned() }
class Sub : Base() {
    fun a() = Base("")
    fun b() = Base[1]
    fun c() { Base[1] = 2 }
    fun d() = Base + 1
    fun e() = 1 in Base
    fun f() = 1 !in Base
    fun g() = Base < 1
    fun h() = -Base
    fun i() = Base infix 1
    fun j() { Base[1]++ }
}
class OtherSub : Other() { fun a() { Other += 1 } }
fun main() {}
// CASE: inherited setters of a library
// NAMES:
// FILE: lib/Lib.kt
package lib
open class VeryBase {
    protected var v = 1
    var w = 1
        protected set
    protected var String.e: Int get() = 1; set(value) {}
}
open class Base { companion object : VeryBase() }
// FILE: Main.kt
import lib.*
class Sub : Base() {
    fun a() { v = 1 }
    fun b() { Base.v = 1 }
    fun c() { w = 1 }
    fun d() { Base.w += 1 }
    fun e() { "".e = 1 }
    fun f() { v++ }
}
fun main() {}
// CASE: inherited setters of a generic class of a library
// NAMES:
// FILE: lib/Lib.kt
package lib
open class VeryBase {
    protected var v = 1
    var w = 1
        protected set
    protected var String.e: Int get() = 1; set(value) {}
}
open class Gen<T> { companion object : VeryBase() }
// FILE: Main.kt
import lib.*
class SubGen : Gen<Int>() {
    fun a() { v = 1 }
    fun b() { Gen.v = 1 }
    fun c() { w = 1 }
    fun d() { Gen.w += 1 }
    fun e() { "".e = 1 }
}
fun main() {}
// CASE: setters and code that doesn't see them
// NAMES:
open class VeryBase {
    var w = 1
        protected set
    protected fun f() = 1
    protected val p = 1
}
open class Base {
    companion object : VeryBase() {
        var z = 1
            protected set
        protected fun g() = 1
        protected val q = 1
    }
}
class Sub : Base() {
    fun a() { Base.w = 2 }
    fun b() { Base.z = 2 }
    fun c() { w = 2 }
    fun d() { z = 2 }
}
class Other {
    fun a() { Base.w = 2 }
    fun b() { Base.z = 2 }
}
fun main() { Base.Companion.g(); Base.q; Base.f(); Base.p }
// CASE: a receiver of the superclass
// NAMES:
open class Loggable { protected fun Any.describe() = "d"; protected val Any.des get() = "e" }
open class Service { companion object : Loggable() }
class Report : Loggable() { fun f() = Service.describe(); fun g() = Service.des }
class Both : Service() {
    fun f() = with(Service.Companion) { "".describe() }
    fun g() = with(Service.Companion) { "".des }
    fun h() = "".des
    fun i() = "".describe()
}
fun main() {}
// CASE: a reified one that isn't static
// NAMES:
// FILE: lib/Lib.kt
package lib
open class Base { companion object { protected inline fun <reified T> nameOf() = T::class.java.name } }
// FILE: Main.kt
import lib.*
class Sub : Base() { fun f() = nameOf<String>() }
fun main() {}
// CASE: nested classes that only the companion inherits
// REJECT: it is protected in 'VeryBase'
open class VeryBase(i: Int) {
    protected constructor() : this(1)
    protected class N
    protected interface J
    protected object O
}
open class Base {
    companion object : VeryBase(1)
    fun a() = VeryBase()
    private val n = VeryBase.N()
    private val o = VeryBase.O
    private fun j(j: VeryBase.J) {}
}
fun main() {}
// CASE: of a private one
// REJECT: it is protected in 'V'
// REJECT: it is private in 'Base'
open class V { protected fun f() = 1; protected val p = 1; protected var q = 1; protected fun String.e() = 1; protected val String.x get() = 1 }
open class Base<T> { private companion object : V() }
class Sub : Base<Int>() {
    fun a() = f()
    fun b() = p
    fun c() { q = 2 }
    fun d() = "".e()
    fun e() = "".x
    fun f1() = Base.f()
    fun g() = Base.p
    fun h() { Base.q = 2 }
}
fun main() {}
// CASE: a value of a type parameter
// REJECT: it is protected in 'V'
open class V { protected fun f() = 1; protected val p = 1 }
class App {
    companion object : V()
    fun <T : Companion> a(t: T) = t.f()
    fun <T : Companion> b(t: T) = t.p
    fun <T : V> c(t: T) = if (t is Companion) t.f() else 0
    fun <T : V> d(t: T) = if (t is Companion) t.p else 0
}
fun main() {}
// CASE: static ones of a class of Java
// REJECT: it is protected in 'J'
// FILE: other/J.java
package other;
public class J { protected static int field = 1; protected static int method() { return 2; } }
// FILE: Main.kt
import other.J
open class Base {
    companion object : J() { fun own() = J.field + J.method() }
    fun a() = J.field
    fun b() = J.method()
    fun c() { J.field = 2 }
}
class Sub : Base() {
    fun a1() = J.field
    fun b1() = J.method()
    fun c1() { J.field++ }
}
fun main() {}
