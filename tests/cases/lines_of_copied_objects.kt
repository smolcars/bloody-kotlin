// LIBRARY: friend
// The class of an object or lambda in an inline function is copied for a caller's lambda. Its code is still that of the inline
// function's file, and the lambda's that of the caller's, as stack traces and debuggers show.
import l.*
import o.*
import kotlin.coroutines.*

fun main() {
    println("object: " + inObject { at() })
    println("nested object: " + inNested { at() })
    println("lambda: " + inLambda { at() })
    println("suspend lambda: " + inSuspend { at() })
    println("reified: " + typed<String>())
    println("library's object: " + libraryObject { at() })
    println("library's lambda: " + libraryLambda { at() })
    println("library's suspend lambda: " + librarySuspend { at() })
    println("library's reified: " + libraryTyped<String>())
    println("twice: " + inObject { inObject { at() } })
    println("inline call: " + inObject { at().let { it + at() } })
    println("through another: " + through { at() })
    println("of this file: " + here { at() })
    println("thrown: " + try { inObject { error("no") } } catch (e: IllegalStateException) {
        e.stackTrace.filter { !it.className.startsWith("java") }.take(4).joinToString { "${it.fileName}:${it.lineNumber}" }
    })
}

inline fun here(crossinline f: () -> String): String =
    object {
        fun go() =
            at() + " " + f() + " " + at()
    }.go()

// FILE: Other.kt
package o

import kotlin.coroutines.*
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

inline fun inLambda(crossinline f: () -> String): String =
    call {
        val own = at()
        own + " " + f() + " " +
            at()
    }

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

inline fun through(crossinline f: () -> String): String {
    val a = at()
    return inObject { a + "/" + at() + "/" + f() }
}

// FILE: lib/Lib.kt
package l

import kotlin.coroutines.*

/** The file and line of the caller. */
fun at(): String = Throwable().stackTrace.first { !it.className.startsWith("l.LibKt") || it.methodName != "at" }.let { "${it.fileName}:${it.lineNumber}" }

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
        fun go() =
            at() + " " + f() + " " +
                at()
    }.go()

inline fun libraryLambda(crossinline f: () -> String): String =
    call {
        val own = at()
        own + " " + f() + " " +
            at()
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
