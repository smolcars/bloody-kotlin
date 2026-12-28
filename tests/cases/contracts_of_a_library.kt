// FILE: lib/Lib.kt
@file:OptIn(ExperimentalContracts::class, ExperimentalExtendedContracts::class)
package lib

import kotlin.contracts.*

fun decode(e: String?): String? {
    contract { (e != null) implies returnsNotNull() }
    return e
}

fun notNumber(e: Any): String? {
    contract { (e !is Number) implies returnsNotNull() }
    return if (e is Number) null else e.toString()
}

inline fun <R> runIf(c: Boolean, block: () -> R): R? {
    contract { c holdsIn block }
    return if (c) block() else null
}

inline fun runIfBoth(a: Any?, b: Boolean, block: () -> Unit) {
    contract { (a is String && !b) holdsIn block }
    if (a is String && !b) block()
}

inline fun Boolean.trueIn(block: () -> Unit) {
    contract { this@trueIn holdsIn block }
    if (this) block()
}

fun isNotString(x: Any): Boolean {
    contract {
        returns(true) implies (x !is String)
        returns(false) implies (x is String)
    }
    return x !is String
}

val String?.present: Boolean
    get() {
        contract { returns(true) implies (this@present != null) }
        return this != null
    }

sealed class Status {
    class Ok : Status()
    class Error(val message: String) : Status()
}

context(s: Status)
val isError: Boolean
    get() {
        contract { returns(true) implies (s is Status.Error) }
        return s is Status.Error
    }

var Any?.text: String?
    get() = null
    set(v) {
        contract { returns() implies (v != null) }
    }

interface Shape { fun area(): Int }
class Square(val side: Int) : Shape { override fun area() = side * side }
class Circle(val r: Int) : Shape { override fun area() = 3 * r * r }

fun isShape(x: Any?): Boolean {
    contract { returns(true) implies (x is Square || x is Circle) }
    return x is Square || x is Circle
}

fun isNamedShape(x: Any?, name: String?): Boolean {
    contract { returns(true) implies ((x is Square && name != null) || x is Circle) }
    return x is Square && name != null || x is Circle
}
// FILE: Main.kt
import lib.*

context(s: Status)
fun message() = if (isError) s.message else "ok"

fun main() {
    println(decode("x").length)
    println(notNumber("ab").length)
    val a: Any = "abc"
    println(runIf(a is String) { a.length })
    val n: Any? = "q"
    runIfBoth(n, false) { println(n.length) }
    (a is String).trueIn { println(a.length) }
    if (!isNotString(a)) println(a.length)
    val t: String? = "t"
    if (t.present) println(t.length)
    val v: String? = "v"
    val o: Any? = null
    o.text = v
    println(v.length)
    with(Status.Error("e") as Status) { println(message()) }
    val sq: Any? = Square(2)
    if (isShape(sq)) println(sq.area())
    val ci: Any? = Circle(1)
    if (isNamedShape(ci, null)) println(ci.area())
}
