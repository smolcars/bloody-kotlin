// CASE: the receiver of a companion block's extension
// NAMES:
class MyColor(val name: String) {
    companion {
        val MyColor.Companion.EXT: MyColor get() = MyColor("x")
        fun String.ok() {}
    }
}
// CASE: Suppress in the code of a companion block
// NAMES: -XXLanguage:+CompanionBlocks
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
const val DIAG = "INITIALIZER_TYPE_MISMATCH"
open class Base { companion object { const val DIAG = "NOTHING" } }
class C {
    companion {
        fun f() {
            @Suppress("INITIALIZER_TYPE_MISMATCH") val hidden: Int = ""
            val shown: Int = ""
            class Local : Base() { @Suppress(DIAG) val shown: Int = "" }
        }
        val lambda = { @Suppress(DIAG) val hidden: Int = "" }
    }
}
// CASE: constants of a companion block in Suppress
// NAMES: -XXLanguage:+CompanionBlocks
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
const val DIAG = "NOTHING"
class C {
    companion { const val DIAG = "NOTHING" }
    companion object { const val DIAG = "INITIALIZER_TYPE_MISMATCH" }
    @Suppress(DIAG) val shown: Int = ""
}
class D {
    companion { const val DIAG = "INITIALIZER_TYPE_MISMATCH" }
    @Suppress(DIAG) val hidden: Int = ""
}
open class E { companion { const val DIAG = "INITIALIZER_TYPE_MISMATCH" } }
class F : E() { @Suppress(DIAG) val inherited: Int = "" }
// CASE: inherited constants of a companion block in Suppress
// NAMES: -XXLanguage:+CompanionBlocks
const val DIAG = "NOTHING"
open class A { companion { const val DIAG = "INITIALIZER_TYPE_MISMATCH" } }
open class B : A() { companion object { const val DIAG = "NOTHING" } }
class C : B() { @Suppress(DIAG) val x1: Int = "" }
open class A2 { companion object { const val DIAG = "INITIALIZER_TYPE_MISMATCH" } }
open class B2 : A2() { companion { const val DIAG = "NOTHING" } }
class C2 : B2() { @Suppress(DIAG) val x2: Int = "" }
class C4 : A() { companion object { const val DIAG = "NOTHING" }
  @Suppress(DIAG) val x4: Int = "" }
// CASE: Suppress in the companion block of a local class
// NAMES: -XXLanguage:+CompanionBlocks
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
const val DIAG = "INITIALIZER_TYPE_MISMATCH"
open class Base { companion object { const val DIAG = "NOTHING" } }
fun f() {
    class L {
        companion {
            fun g() {
                @Suppress("INITIALIZER_TYPE_MISMATCH") val hidden: Int = ""
                val shown: Int = ""
                class Local : Base() { @Suppress(DIAG) val shown: Int = "" }
            }
        }
        inner class N { fun n() { @Suppress("INITIALIZER_TYPE_MISMATCH") val hidden: Int = "" } }
    }
}
// CASE: interface companion invoke
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
interface I {
    companion object {
        operator fun invoke(): Int = 1
    }
}

class Outer {
    interface J {
        companion object {
            operator fun invoke(): Int = 1
        }
    }

    fun test() = J() + I()
}

fun test() = I() + Outer.J()
// CASE: block member expect
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
class C {
    companion {
        expect fun f(): String
        actual fun g() {}
        expect val x: String
        var y = 1
            internal set
    }
}
// CASE: import of a block extension member
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
package test

import test.MyColor.EXT
import test.MyColor.MISSING

class MyColor(val name: String) {
    companion {
        val MyColor.EXT: MyColor get() = MyColor("ext")
    }
}

val c: MyColor = EXT
// CASE: safe call on a class without a companion
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class Test
fun ff() {
    val a = Test?.FOO
    val b = Test?.foo()
}
// CASE: operator on a class without a companion object
// NAMES:
// ONLY OURS: Main.kt:11:6: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:12:8: warning: RETURN_VALUE_NOT_USED
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class X {
    companion object {
        operator fun plus(a: String) = 1
        operator fun rangeTo(a: String) = 1
        operator fun contains(a: String) = true
    }
}
fun f() {
    class X(y: Int)
    X + ""
    X..""
    "" in X
    X < ""
}
// CASE: reference of a class's member for a companion's type
// NAMES:
class C {
    fun bar(x: CharSequence): Int = 1
    companion object { fun baz(x: String): Int = 1 }
}
fun foo1(x: (String) -> Int) {}
fun main() { foo1(C::bar) }
// CASE: an operator imported as a companion's invoke
// NAMES:
package p

import p.times as invoke

class B {
    companion object
}

operator fun B.Companion.times(other: B): B = B()

fun test() {
    p.B(B())
    B(B())
}
// CASE: a companion block's members for a function type with a receiver
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
import kotlin.reflect.*
fun <T> accept(t: T) { }
class C {
    fun baz(x: Int) {}
    companion {
        fun foo() {}
        fun bar(s: String) = s
        val readonly = 1
    }
}
fun test() {
    accept<(C) -> Unit>(C::foo)
    accept<(C, String) -> String>(C::bar)
    accept<(C, Int) -> Unit>(C::baz)
    accept<(C) -> Int>(C::readonly)
    accept<KProperty1<C, Int>>(C::readonly)
    accept<() -> Unit>(C::foo)
    accept<(String) -> String>(C::bar)
    accept<KProperty0<Int>>(C::readonly)
}
// CASE: inner class constructors of implicit receivers and companions
// NAMES:
open class Outer<E> { inner class Inner<F> }
class A {
    companion object : Outer<String>()
    fun foo() { val y: Outer<String>.Inner<Char> = Inner<Char>() }
}
class B { inner class Inner }
fun B.main() { val r = ::Inner }
fun Int.main() { ::Inner }
class C {
    inner class Inner
    companion object { fun Inner(x: String) {} }
}
fun foo() {
    C.Inner("")
    C.Inner()
}
// CASE: delegate past a class without a companion
// NAMES:
import kotlin.reflect.KProperty
class X {
    companion object {
        operator fun getValue(thisRef: Any?, property: KProperty<*>) = ""
    }
}
fun test() {
    class X(y: Int)
    val d by X
    X + ""
}
// CASE: assignment to a built-in type's companion
// NAMES:
typealias S = String
fun f() {
    Char = 1
    S = 2
    Int += 1
    Int++
}
// CASE: protected members of a superclass's companion
// NAMES:
open class VeryBase { protected fun baz() {} }
abstract class A {
    companion object : VeryBase() {
        protected val P: String = ""
        protected fun f() = ""
        fun inside() = baz()
    }
}
class B : A() {
    val y = P
    val w = f()
    fun g() = baz()
}
// CASE: companion extensions need CompanionExtensions
// NAMES:
class C
companion fun C.foo() = 1
companion val C.bar = 1
fun use(c: C) = c.foo() + c.bar
// CASE: setters of block extension members
// NAMES:
class C {
    companion {
        var Int.x: Int
            get() = 1
            set(v): String {}
        var Int.y: Int
            get() = 1
            set(v): Unit {}
    }
}
// CASE: companion extensions of what is no class, after a class with type arguments
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
class Box<T>
companion fun Missing.f() {}
fun use() {
    Box<Int>.f()
}
