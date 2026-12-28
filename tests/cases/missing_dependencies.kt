// NAMES:
// A library's declarations name classes of a module that isn't on the class path.
// FILE: hidden/r.kt
package r

interface Missed { fun foo() = 1 }
class Some
class Gen<T>
@Target(AnnotationTarget.TYPE) annotation class Anno
// FILE: lib/l.kt
package l

import r.*

interface Mid : Missed
class Impl : Mid {
    fun own() = 1
    val Mid.all: Missed? get() = null
}
open class Base {
    fun take(s: Some?) {}
    fun give(): Some? = null
    fun plain() = 1
}
typealias ToSome = Some
fun annotated(): @Anno String = ""
fun interface Sam { fun foo(x: @Anno String) }
class Box<B>
fun boxed(): Box<Gen<Any?>> = Box()
fun takeBoxed(b: Box<Gen<Any?>>) {}
// CASE: function without one
// FILE: Main.kt
package a

fun f(b: l.Base) = b.plain()
// CASE: parameter
// FILE: Main.kt
package a

fun f(b: l.Base) = b.take(null)
// CASE: result
// FILE: Main.kt
package a

fun f(b: l.Base) = b.give()
// CASE: constructor
// FILE: Main.kt
package a

import l.Impl

fun f() = Impl()
fun g() = l.Base()
// CASE: own member
// FILE: Main.kt
package a

fun f(i: l.Impl) = i.own()
// CASE: supertype's supertype
// FILE: Main.kt
package a

class C : l.Mid
// CASE: extension of a member
// ONLY JETBRAINS: Main.kt:4:26: MISSING_DEPENDENCY_SUPERCLASS
// FILE: Main.kt
package a

fun l.Impl.t() { val x = all }
// CASE: alias
// FILE: Main.kt
package a

fun f(): l.ToSome? = null
// CASE: annotated type written out
// FILE: Main.kt
package a

fun f(): String = l.annotated()
// CASE: annotated type of a local
// FILE: Main.kt
package a

fun f() { val x = l.annotated() }
// CASE: annotated type of a function
// FILE: Main.kt
package a

fun f() = l.annotated()
// CASE: annotated type of a property
// FILE: Main.kt
package a

val v = l.annotated()
// CASE: annotated type of a lambda's parameter
// FILE: Main.kt
package a

fun f() { val s = l.Sam {} }
// CASE: type argument
// FILE: Main.kt
package a

fun f() { val a = l.boxed(); l.takeBoxed(a) }
