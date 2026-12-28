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
// NAMES:
// FILE: Main.kt
package a

fun f(b: l.Base) = b.plain()
// CASE: parameter
// MESSAGES:
// FILE: Main.kt
package a

fun f(b: l.Base) = b.take(null)
// CASE: result
// MESSAGES:
// FILE: Main.kt
package a

fun f(b: l.Base) = b.give()
// CASE: constructor
// MESSAGES:
// FILE: Main.kt
package a

import l.Impl

fun f() = Impl()
fun g() = l.Base()
// CASE: own member
// MESSAGES:
// FILE: Main.kt
package a

fun f(i: l.Impl) = i.own()
// CASE: supertype's supertype
// MESSAGES:
// FILE: Main.kt
package a

class C : l.Mid
// CASE: extension of a member
// NAMES:
// ONLY JETBRAINS: Main.kt:4:26: MISSING_DEPENDENCY_SUPERCLASS
// FILE: Main.kt
package a

fun l.Impl.t() { val x = all }
// CASE: alias
// MESSAGES:
// FILE: Main.kt
package a

fun f(): l.ToSome? = null
// CASE: annotated type written out
// NAMES:
// FILE: Main.kt
package a

fun f(): String = l.annotated()
// CASE: annotated type of a local
// NAMES:
// FILE: Main.kt
package a

fun f() { val x = l.annotated() }
// CASE: annotated type of a function
// NAMES:
// FILE: Main.kt
package a

fun f() = l.annotated()
// CASE: annotated type of a property
// NAMES:
// FILE: Main.kt
package a

val v = l.annotated()
// CASE: annotated type of a lambda's parameter
// NAMES:
// FILE: Main.kt
package a

fun f() { val s = l.Sam {} }
// CASE: type argument
// NAMES:
// FILE: Main.kt
package a

fun f() { val a = l.boxed(); l.takeBoxed(a) }
// CASE: message about a type argument
// REJECT: cannot access class 'r.Gen'
// REJECT: type mismatch: inferred type is Box<out Gen<Any?>> but Box<Gen<Any?>> was expected
// FILE: Main.kt
package a

fun f() { val a = l.boxed(); l.takeBoxed(a) }
// CASE: messages about an extension of a member
// REJECT: cannot access class 'r.Missed'
// REJECT: cannot access 'r.Missed' which is a supertype of 'l.Impl'
// FILE: Main.kt
package a

fun l.Impl.t() { val x = all }
// CASE: message about an annotation
// REJECT: type annotation class 'Anno' of the inferred type is inaccessible
// FILE: Main.kt
package a

fun f() = l.annotated()
