// EnclosingMethod of objects and local classes inside crossinline suspend lambdas passed to library inline functions matches kotlinc.
import kotlin.coroutines.*
import lib.*

class Ordinary(val x: Int) {
    fun libCrossSusp(): suspend () -> Any = libSusp { object {} }
    fun libCrossSuspLocal(): suspend () -> Any = libSusp {
        class Local
        Local()
    }
    fun libCrossObj(): LibRun = libObj { object {} }
    fun libCrossSuspNested(): suspend () -> Any = { runSusp(libSusp { object {} }) }
    fun libCrossObjNested(): suspend () -> Any = { libObj { object {} }.go() }
}

@JvmInline value class Box(val x: Int) {
    fun libCrossSusp(): suspend () -> Any = libSusp { object {} }
    fun libCrossSuspLocal(): suspend () -> Any = libSusp {
        class Local
        Local()
    }
    fun libCrossObj(): LibRun = libObj { object {} }
    fun libCrossSuspNested(): suspend () -> Any = { runSusp(libSusp { object {} }) }
    fun libCrossObjNested(): suspend () -> Any = { libObj { object {} }.go() }
}

fun runSusp(block: suspend () -> Any): Any {
    var res: Any? = null
    block.startCoroutine(Continuation(EmptyCoroutineContext) { res = it.getOrThrow() })
    return res!!
}

fun describe(label: String, obj: Any?) {
    val c = obj!!.javaClass
    println("$label|${c.enclosingClass?.name}|${c.enclosingMethod}|${c.enclosingConstructor}")
}

fun main() {
    val o = Ordinary(1)
    describe("ord.libCrossSusp", runSusp(o.libCrossSusp()))
    describe("ord.libCrossSuspLocal", runSusp(o.libCrossSuspLocal()))
    describe("ord.libCrossObj", runSusp { o.libCrossObj().go() })
    describe("ord.libCrossSuspNested", runSusp(o.libCrossSuspNested()))
    describe("ord.libCrossObjNested", runSusp(o.libCrossObjNested()))

    val b = Box(1)
    describe("box.libCrossSusp", runSusp(b.libCrossSusp()))
    describe("box.libCrossSuspLocal", runSusp(b.libCrossSuspLocal()))
    describe("box.libCrossObj", runSusp { b.libCrossObj().go() })
    describe("box.libCrossSuspNested", runSusp(b.libCrossSuspNested()))
    describe("box.libCrossObjNested", runSusp(b.libCrossObjNested()))
}

// FILE: lib/lib.kt
package lib

interface LibRun {
    suspend fun go(): Any
}

inline fun libSusp(crossinline f: suspend () -> Any): suspend () -> Any = { f() }

inline fun libObj(crossinline f: suspend () -> Any): LibRun = object : LibRun {
    override suspend fun go(): Any = f()
}
