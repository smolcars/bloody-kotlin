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
