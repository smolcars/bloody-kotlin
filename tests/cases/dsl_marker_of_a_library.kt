// FILE: lib/Dsl.kt
package dsl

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
// FILE: Main.kt
// CASE: used
import dsl.*

fun inner(block: (@M B).() -> Unit) = B().block()

fun f() {
    outer {
        inner {
            b()
            this@outer.a()
        }
    }
}

fun main() = f()
// CASE: outer receiver
// REJECT: 'a' cannot be called in this context with an implicit receiver
import dsl.*

fun inner(block: (@M B).() -> Unit) = B().block()

fun f() {
    outer {
        inner {
            a()
        }
    }
}
