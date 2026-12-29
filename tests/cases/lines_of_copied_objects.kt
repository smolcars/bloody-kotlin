// LIBRARY: friend
// The class of an object or lambda in an inline function is copied for a caller's lambda. Its code is still that of the inline
// function's file, as stack traces and debuggers show.
import l.*
import o.*

fun main() {
    println("object: " + inObject { at() })
    println("nested object: " + inNested { "x" })
    println("suspend lambda: " + inSuspend { "x" })
    println("reified: " + typed<String>())
    println("library's object: " + libraryObject { "x" })
    println("library's lambda: " + libraryLambda { "x" })
    println("library's suspend lambda: " + librarySuspend { "x" })
    println("library's reified: " + libraryTyped<String>())
    println("twice: " + inObject { inObject { at() } })
    println("inline call: " + inObject { at().let { it + at() } })
    println("through another: " + through { at() })
    println("of this file: " + here { at() })
    println("superclass: " + inSuperclass { at() })
    println("suspend superclass: " + inSuspendSuperclass { "x" })
    println("delegate: " + inDelegate { "x" })
    println("suspend function: " + resumed { inSuspendFunction { at() } })
    println("not copied: " + resumed { Own() })
    println("library's superclass: " + librarySuperclass { "x" })
    println("library's reified suspend function: " + resumed { libraryTypedSuspend<String> { "x" } })
    println("library's twice: " + libraryTwice { "x" })
    println("caller in the library's object: " + order(libraryText { at() }.text()))
    println("thrown: " + try { inObject { error("no") } } catch (e: IllegalStateException) { place(e.stackTrace.first { it.className != "l.LibKt" }) })
}

/** Which lines the caller's code gets in a library's file depends on how the library was compiled, but they're after those of the object. */
fun order(places: String): String {
    val (first, caller, last) = places.split(" ")
    return "$first, ${caller.substringBefore(":")} ${caller.substringAfter(":").toInt() > last.substringAfter(":").toInt()}"
}

class Own : Go {
    override suspend fun go(): String {
        pause()
        return resumer()
    }
}

inline fun here(crossinline f: () -> String): String =
    object {
        fun go() =
            at() + " " + f() + " " + at()
    }.go()

// FILE: Other.kt
package o

import l.*

// These lines
// are here
// so that the functions'
// lines
// are past the end
// of the main file,
// which is
// shorter
// than this one.
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//

inline fun inObject(crossinline f: () -> String): String =
    object {
        val first = at()
        fun go(): String {
            val own = at()
            return "$first $own " + f() + " " + at().let { it + "+" + at() }
        }
    }.go()

inline fun inNested(crossinline f: () -> String): String =
    object {
        fun go() = object {
            fun deep() =
                at() + " " + f()
        }.deep() + " " +
            at()
    }.go()

inline fun inSuspend(crossinline f: suspend () -> String): String =
    start {
        val own = at()
        own + " " + f() + " " +
            at()
    }

inline fun <reified T> typed(): String =
    object {
        fun go() =
            at() + T::class.simpleName
    }.go()

inline fun inSuperclass(crossinline f: () -> String): String =
    object : Base({
        at() + " " + f()
    }) {}.f()

inline fun inSuspendSuperclass(crossinline f: () -> String): String =
    start(object : SuspendBase({
        at() + " " + f()
    }) {}.f)

inline fun inDelegate(crossinline f: () -> String): String =
    object : Text by Made({
        at() + " " + f()
    }) {}.text()

inline fun inSuspendFunction(crossinline f: () -> String): Go =
    object : Go {
        override suspend fun go(): String {
            val own = at()
            pause()
            return own + " " + f() + " " + resumer() + " " +
                at()
        }
    }

inline fun through(crossinline f: () -> String): String = inObject { at() + "/" + f() }

// FILE: lib/Lib.kt
package l

import kotlin.coroutines.*

/** The file and line of the caller. */
fun at(): String = place(Throwable().stackTrace.first { it.className != "l.LibKt" || it.methodName.startsWith("library") })

fun place(e: StackTraceElement) = "${e.fileName}:${e.lineNumber}"

fun call(f: () -> String): String = f()

fun start(f: suspend () -> String): String {
    var result = ""
    f.startCoroutine(Continuation(EmptyCoroutineContext) { result = it.getOrThrow() })
    return result
}

open class Base(val f: () -> String)

open class SuspendBase(val f: suspend () -> String)

interface Text {
    fun text(): String
}

class Made(val f: () -> String) : Text {
    override fun text() = f()
}

interface Go {
    suspend fun go(): String
}

var paused: Continuation<Unit>? = null

suspend fun pause() = suspendCoroutine<Unit> { paused = it }

/** The file and line of the continuation that resumed the caller. */
fun resumer(): String = place(Throwable().stackTrace.first { it.methodName == "invokeSuspend" })

fun resumed(make: () -> Go): String {
    var result = ""
    val waiting: suspend () -> String = { make().go() }
    waiting.startCoroutine(Continuation(EmptyCoroutineContext) { result = it.getOrThrow() })
    paused!!.resume(Unit)
    return result
}

//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//

inline fun libraryObject(crossinline f: () -> String): String =
    object {
        fun go(): String {
            val first = at()
            val given = f()
            return "$first $given ${at()}"
        }
    }.go()

inline fun libraryLambda(crossinline f: () -> String): String =
    call {
        val first = at()
        val given = f()
        "$first $given ${at()}"
    }

inline fun librarySuspend(crossinline f: suspend () -> String): String =
    start {
        val own = at()
        own + " " + f() + " " +
            at()
    }

inline fun <reified T> libraryTyped(): String =
    object {
        fun go() =
            at() + T::class.simpleName
    }.go()

inline fun librarySuperclass(crossinline f: () -> String): String =
    object : Base({
        at() + " " + f()
    }) {}.f()

inline fun libraryText(crossinline f: () -> String): Text =
    object : Text {
        override fun text(): String {
            val first = at()
            val given = f()
            return "$first $given ${at()}"
        }
    }

inline fun <reified T> libraryTypedSuspend(crossinline f: () -> String): Go =
    object : Go {
        override suspend fun go(): String {
            val own = at() + T::class.simpleName
            pause()
            return own + " " + f() + " " + resumer() + " " +
                at()
        }
    }

inline fun libraryTwice(crossinline f: () -> String): String = libraryObject { at() + "/" + f() }
