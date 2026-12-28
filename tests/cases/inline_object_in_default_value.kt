// FILE: lib/Lib.kt
package lib

// Other packages create the objects of an inline function's default values and of inline accessors too.
interface R { fun go(): Int }
inline fun plain(r: R = object : R { override fun go() = 7 }): R = r
inline fun nested(r: R = object : R { override fun go() = object : R { override fun go() = 8 }.go() }): R = r
inline fun <reified T> named(t: T, r: () -> R = { object : R { override fun go() = T::class.java.name.length } }): R = r()
fun ordinary(r: R = object : R { override fun go() = 9 }): R = r
class Member(val n: Int) {
    inline fun member(r: R = object : R { override fun go() = n }): R = r
    inline val getter: R get() = object : R { override fun go() = n + 1 }
    inline var setter: Int
        get() = 0
        set(value) { last = object : R { override fun go() = n + value } }
}
@JvmInline value class Value(val n: Int) {
    inline fun member(r: R = object : R { override fun go() = n }): R = r
    inline val getter: R get() = object : R { override fun go() = n + 1 }
}
var last: R = ordinary()
// FILE: Main.kt
package app

import lib.*

fun main() {
    println("${plain().go()} ${nested().go()} ${named("").go()} ${named(1L).go()} ${ordinary().go()}")
    val m = Member(3)
    m.setter = 5
    println("${m.member().go()} ${m.getter.go()} ${last.go()} ${Value(4).member().go()} ${Value(4).getter.go()}")
}
