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
    println("thrown: " + try { inObject { error("no") } } catch (e: IllegalStateException) { place(e.stackTrace.first { it.className != "l.LibKt" }) })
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
