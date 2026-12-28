// FILE: lib/Lib.kt
@file:Suppress("NOT_YET_SUPPORTED_IN_INLINE")

package lib

// Other packages create the objects of inline extension properties, and those in local functions and classes in inline code, too.
interface R { fun go(): Int }
inline val String.extended: R get() = object : R { override fun go() = this@extended.length + 1 }
inline val String.withLambda: R get() = object : R {
    override fun go(): Int {
        val f: () -> Int = { this@withLambda.length + 10 }
        return f()
    }
}
val String.byGetter: R inline get() = object : R { override fun go() = this@byGetter.length + 20 }
var last = 0
inline var String.written: Int
    get() = length
    set(value) { last = object : R { override fun go() = value + length }.go() }
class Holder(val n: Int) {
    inline val String.member: R get() = object : R { override fun go() = n + length }
}
inline fun localClass(): R = object : R {
    override fun go(): Int {
        class Local : R { override fun go() = object : R { override fun go() = 45 }.go() }
        return Local().go()
    }
}
inline fun innerClass(): R = object : R {
    override fun go(): Int {
        class Local { inner class Deep { fun made(): R = object : R { override fun go() = 46 } } }
        return Local().Deep().made().go()
    }
}
inline fun inDefault(r: R = run {
    fun make(): R = object : R { override fun go() = 42 }
    make()
}): R = r
inline fun inBody(): R {
    fun make(): R = object : R { override fun go() = 43 }
    return make()
}
inline fun deeper(): R {
    fun make(): R {
        fun inner(): R = object : R { override fun go() = 44 }
        return inner()
    }
    return make()
}
// Nobody copies the code that creates these objects, so nobody fills in the type arguments there.
inline fun <reified T> reifiedLocalClass(): R = object : R {
    override fun go(): Int {
        class Local : R { override fun go() = object : R { override fun go() = 47 }.go() }
        return Local().go()
    }
}
inline fun <reified T> reifiedLocalFunction(): R {
    fun make(): R = object : R { override fun go() = 48 }
    return make()
}
inline fun <reified T> reifiedInDefault(r: R = run {
    fun make(): R = object : R { override fun go() = 49 }
    make()
}): R = r
inline fun <reified T> reifiedInitializer(): R {
    class Local { val made = object : R { override fun go() = 51 } }
    return Local().made
}
// But they do copy these.
inline fun <reified T> named(): R = object : R {
    override fun go(): Int {
        fun make(): R = object : R { override fun go() = T::class.simpleName!!.length }
        return make().go()
    }
}
inline fun <reified T> inInitializer(): R = object : R {
    val made = object : R { override fun go() = T::class.simpleName!!.length + 50 }
    override fun go() = made.go()
}
// The objects in a local class's constructors
inline fun constructorDefault(): R = object : R {
    override fun go(): Int {
        class Local(val made: R = object : R { override fun go() = 52 })
        return Local().made.go()
    }
}
inline fun otherConstructor(): R = object : R {
    override fun go(): Int {
        class Local(val made: R) { constructor() : this(object : R { override fun go() = 53 }) }
        return Local().made.go()
    }
}
// FILE: Main.kt
package app

import lib.*

fun main() {
    println("${"ab".extended.go()} ${"ab".withLambda.go()} ${"ab".byGetter.go()} ${with(Holder(5)) { "ab".member.go() }}")
    "abc".written = 4
    println("$last ${"abc".written} ${localClass().go()} ${innerClass().go()}")
    println("${inDefault().go()} ${inBody().go()} ${deeper().go()}")
    println("${reifiedLocalClass<String>().go()} ${reifiedLocalFunction<String>().go()} ${reifiedInDefault<String>().go()} ${reifiedInitializer<String>().go()}")
    println("${constructorDefault().go()} ${otherConstructor().go()}")
    println("${named<String>().go()} ${inInitializer<String>().go()}")
}
