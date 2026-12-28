// FILE: lib/Lib.kt
// A local function in an inline function's object belongs to the class of each copy.
package lib

interface R { fun go(): Int }

class C(val n: Int) {
    inline fun <reified T> named(): R = object : R {
        val k = 1
        override fun go(): Int {
            fun length() = k + n + T::class.java.name.length
            return length()
        }
    }

    inline fun <reified T> nested(): R = object : R {
        val k = 2
        override fun go(): Int {
            fun length(more: Int = k) = k + n + more + T::class.java.name.length
            return object : R { override fun go() = length() + listOf(1, 2).sumOf(::length) }.go()
        }
    }
}

fun own() = C(5).named<Int>().go() + C(6).nested<Int>().go()

// FILE: Main.kt
import lib.C
import lib.own

fun main() {
    println(C(1).named<String>().go())
    println(C(2).named<Any>().go())
    println(C(3).nested<String>().go())
    println(C(4).nested<Any>().go())
    println(own())
}
