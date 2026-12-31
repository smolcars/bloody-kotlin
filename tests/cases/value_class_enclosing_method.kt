// EnclosingMethod of objects and local classes declared in value class members and constructors matches kotlinc.
import kotlin.coroutines.*

interface Maker {
    fun ifaceMethod(): Any
}

fun interface SuspSam {
    suspend fun run(): Any
}

interface SuspRun {
    suspend fun go(): Any
}

fun runNow(f: () -> Any): Any = f()
inline fun wrap(crossinline f: () -> Any): () -> Any = { f() }
inline fun wrapFwd(crossinline g: () -> Any): () -> Any = wrap { g() }
inline fun wrapDirectFwd(crossinline g: () -> Any): () -> Any = wrap(g)
inline fun wrapWithBookends(crossinline f: () -> Any): () -> Triple<Any, Any, Any> = {
    val before = object {}
    val mid = f()
    val after = object {}
    Triple(before, mid, after)
}
inline fun wrapSusp(crossinline f: () -> Any): suspend () -> Any = { f() }
inline fun srcSusp(crossinline f: suspend () -> Any): suspend () -> Any = { f() }
inline fun srcSam(crossinline f: suspend () -> Any): SuspSam = SuspSam { f() }
inline fun srcObj(crossinline f: suspend () -> Any): SuspRun = object : SuspRun {
    override suspend fun go(): Any = f()
}
inline fun crossObj(crossinline f: () -> Any): () -> Any = {
    object {
        fun v() = f()
    }.v()
}

@JvmInline value class Other(val s: String)
@JvmInline value class Inner(val n: Int)

class Ordinary(val x: Int) {
    fun make(): Any = object {}
    fun make(n: Int): Any = object {}
    fun make(o: Other): Any = object {}
    fun suspLambdaObj(): suspend () -> Any = { object {} }
    fun suspLambdaLocal(): suspend () -> Any = {
        class Local
        Local()
    }
    fun serialLambdaObj(): () -> Any = @JvmSerializableLambda { object {} }
    fun serialLambdaLocal(): () -> Any = @JvmSerializableLambda {
        class Local
        Local()
    }
    fun serialNested(): () -> Any = @JvmSerializableLambda { runNow { object {} } }
    fun suspNestedIndy(): suspend () -> Any = { ({ object {} })() }
    fun suspSam(): SuspSam = SuspSam { object {} }
    fun crossSusp(): suspend () -> Any = srcSusp { object {} }
    fun crossSuspLocal(): suspend () -> Any = srcSusp {
        class Local
        Local()
    }
    fun crossSuspCap(): suspend () -> Any = srcSusp {
        object {
            val captured = x
        }
    }
    fun crossSuspSam(): SuspSam = srcSam { object {} }
    fun crossSuspObj(): SuspRun = srcObj { object {} }
    fun crossSuspNested(): suspend () -> Any = { runSusp(srcSusp { object {} }) }
    fun crossObjInSusp(): suspend () -> Any = { crossObj { object {} }() }
    inline fun inlineWrap(before: () -> Unit): () -> Any {
        before()
        return wrap { object {} }
    }
    inline fun inlineWrapFwd(before: () -> Unit): () -> Any {
        before()
        return wrapFwd { object {} }
    }
    inline fun inlineWrapDirectFwd(before: () -> Unit): () -> Any {
        before()
        return wrapDirectFwd { object {} }
    }
    fun suspWrap(): suspend () -> Any = { wrap { object {} }() }
    fun serialWrap(): () -> Any = @JvmSerializableLambda { wrap { object {} }() }
    inline fun inlineWrapBookends(before: () -> Unit): () -> Triple<Any, Any, Any> {
        before()
        return wrapWithBookends { object {} }
    }
    fun wrapSuspDirect(): suspend () -> Any = wrapSusp { object {} }
}

@JvmInline value class RefBox(val s: String) {
    fun make(): Any = object {}
    fun make(n: Int): Any = object {}
}

@JvmInline value class OuterVal(val inner: Inner) {
    fun make(): Any = object {}
    fun make(k: Int): Any = object {}
}

@JvmInline value class OuterNull(val inner: Inner?) {
    fun make(): Any = object {}
}

@JvmInline value class Gen<T>(val v: T) {
    fun make(): Any = object {}
    fun make(other: T): Any = object {}
    init { initObj = object {} }
    constructor(a: T, b: Int) : this(a) { secObj = object {} }
    companion object {
        var initObj: Any? = null
        var secObj: Any? = null
        fun compMake(): Any = object {}
    }
}

@JvmInline value class GenBound<T : Number>(val v: T) {
    fun make(): Any = object {}
}

@JvmInline value class Box(val x: Int) : Maker {
    fun make(): Any = object {}
    fun make(n: Int): Any = object {}
    fun make(o: Other): Any = object {}
    fun retVal(): Other {
        retValObj = object {}
        return Other("r")
    }
    var prop: Any
        get() = object {}
        set(v) {
            setterObj = object {}
        }
    override fun ifaceMethod(): Any = object {}
    override fun toString(): String {
        toStringObj = object {}
        return "Box($x)"
    }
    fun localClass(): Any {
        class Local
        return Local()
    }
    fun Int.ext(): Any = object {}
    fun callExt(): Any = 1.ext()
    internal fun internalMethod(): Any = object {}
    fun inLambda(): () -> Any = { object {} }
    fun suspLambdaObj(): suspend () -> Any = { object {} }
    fun suspLambdaLocal(): suspend () -> Any = {
        class Local
        Local()
    }
    fun serialLambdaObj(): () -> Any = @JvmSerializableLambda { object {} }
    fun serialLambdaLocal(): () -> Any = @JvmSerializableLambda {
        class Local
        Local()
    }
    fun serialLambdaTyped(): (Int) -> String = @JvmSerializableLambda { n ->
        serialTypedObj = object {}
        "$x:$n"
    }
    fun serialNested(): () -> Any = @JvmSerializableLambda { runNow { object {} } }
    fun suspNestedIndy(): suspend () -> Any = { ({ object {} })() }
    fun suspSam(): SuspSam = SuspSam { object {} }
    fun crossSusp(): suspend () -> Any = srcSusp { object {} }
    fun crossSuspLocal(): suspend () -> Any = srcSusp {
        class Local
        Local()
    }
    fun crossSuspCap(): suspend () -> Any = srcSusp {
        object {
            val captured = x
        }
    }
    fun crossSuspSam(): SuspSam = srcSam { object {} }
    fun crossSuspObj(): SuspRun = srcObj { object {} }
    fun crossSuspNested(): suspend () -> Any = { runSusp(srcSusp { object {} }) }
    fun crossObjInSusp(): suspend () -> Any = { crossObj { object {} }() }
    inline fun inlineWrap(before: () -> Unit): () -> Any {
        before()
        return wrap { object {} }
    }
    inline fun inlineWrapFwd(before: () -> Unit): () -> Any {
        before()
        return wrapFwd { object {} }
    }
    inline fun inlineWrapDirectFwd(before: () -> Unit): () -> Any {
        before()
        return wrapDirectFwd { object {} }
    }
    fun suspWrap(): suspend () -> Any = { wrap { object {} }() }
    fun serialWrap(): () -> Any = @JvmSerializableLambda { wrap { object {} }() }
    inline fun inlineWrapBookends(before: () -> Unit): () -> Triple<Any, Any, Any> {
        before()
        return wrapWithBookends { object {} }
    }
    fun wrapSuspDirect(): suspend () -> Any = wrapSusp { object {} }
    fun suspNestedObj(): suspend () -> Any = {
        object {
            fun inner(): Any = object {}
        }.inner()
    }
    inline fun inl(f: () -> Any): Any = f()
    fun inlDirect(): Any = inl { object {} }
    fun nested(): Any = object {
        fun inner(): Any = object {}
    }.inner()
    suspend fun susp(): Any = object {}
    constructor(a: Int, b: Int) : this(a + b) {
        secObj = object {}
    }
    constructor(vararg items: Int) : this(items.size) {
        varargCtorObj = object {}
    }
    init {
        initObj = object {}
    }
    companion object {
        var initObj: Any? = null
        var secObj: Any? = null
        var varargCtorObj: Any? = null
        var retValObj: Any? = null
        var setterObj: Any? = null
        var toStringObj: Any? = null
        var serialTypedObj: Any? = null
        fun compMake(): Any = object {}
    }
}

fun Box.topExt(): Any = object {}

fun runSusp(block: suspend () -> Any): Any {
    var res: Any? = null
    block.startCoroutine(Continuation(EmptyCoroutineContext) { res = it.getOrThrow() })
    return res!!
}

fun describe(label: String, obj: Any?) {
    val c = obj!!.javaClass
    println("$label|${c.enclosingClass?.name}|${c.enclosingMethod}|${c.enclosingConstructor}")
}

fun describeBookends(label: String, t: Triple<Any, Any, Any>) {
    describe("$label.mid", t.second)
    val bm = t.first.javaClass.enclosingMethod
    val mm = t.second.javaClass.enclosingMethod
    val am = t.third.javaClass.enclosingMethod
    println("$label.bookends|same=${bm == am}|beforeDiff=${bm != mm}|afterDiff=${am != mm}|name=${bm?.name}")
}

fun main() {
    val o = Ordinary(1)
    describe("ord.make()", o.make())
    describe("ord.make(Int)", o.make(2))
    describe("ord.make(Other)", o.make(Other("a")))
    describe("ord.suspLambdaObj", runSusp(o.suspLambdaObj()))
    describe("ord.suspLambdaLocal", runSusp(o.suspLambdaLocal()))
    describe("ord.serialLambdaObj", o.serialLambdaObj()())
    describe("ord.serialLambdaLocal", o.serialLambdaLocal()())
    describe("ord.serialNested", o.serialNested()())
    describe("ord.suspNestedIndy", runSusp(o.suspNestedIndy()))
    describe("ord.suspSam", runSusp { o.suspSam().run() })
    describe("ord.crossSusp", runSusp(o.crossSusp()))
    describe("ord.crossSuspLocal", runSusp(o.crossSuspLocal()))
    describe("ord.crossSuspCap", runSusp(o.crossSuspCap()))
    describe("ord.crossSuspSam", runSusp { o.crossSuspSam().run() })
    describe("ord.crossSuspObj", runSusp { o.crossSuspObj().go() })
    describe("ord.crossSuspNested", runSusp(o.crossSuspNested()))
    describe("ord.crossObjInSusp", runSusp(o.crossObjInSusp()))
    describe("ord.inlineWrap", o.inlineWrap {}())
    describe("ord.inlineWrapFwd", o.inlineWrapFwd {}())
    describe("ord.inlineWrapDirectFwd", o.inlineWrapDirectFwd {}())
    describe("ord.suspWrap", runSusp(o.suspWrap()))
    describe("ord.serialWrap", o.serialWrap()())
    describeBookends("ord.inlineWrapBookends", o.inlineWrapBookends {}())
    describe("ord.wrapSuspDirect", runSusp(o.wrapSuspDirect()))

    val rb = RefBox("hi")
    describe("refBox.make()", rb.make())
    describe("refBox.make(Int)", rb.make(2))

    describe("outerVal.make()", OuterVal(Inner(1)).make())
    describe("outerVal.make(Int)", OuterVal(Inner(1)).make(2))
    describe("outerNull.make()", OuterNull(null).make())

    val g = Gen("hi")
    describe("gen.init", Gen.initObj)
    Gen("hi", 1)
    describe("gen.secCtor", Gen.secObj)
    describe("gen.make()", g.make())
    describe("gen.make(T)", g.make("yo"))
    describe("gen.compMake()", Gen.compMake())
    describe("genBound.make()", GenBound(1).make())

    val b = Box(1)
    describe("box.init", Box.initObj)
    Box(1, 2)
    describe("box.secCtor", Box.secObj)
    Box(1, 2, 3)
    describe("box.varargCtor", Box.varargCtorObj)
    describe("box.make()", b.make())
    describe("box.make(Int)", b.make(2))
    describe("box.make(Other)", b.make(Other("a")))
    b.retVal()
    describe("box.retVal", Box.retValObj)
    describe("box.prop.get", b.prop)
    b.prop = Unit
    describe("box.prop.set", Box.setterObj)
    describe("box.ifaceMethod", b.ifaceMethod())
    b.toString().length
    describe("box.toString", Box.toStringObj)
    describe("box.localClass", b.localClass())
    describe("box.callExt", b.callExt())
    describe("box.internalMethod", b.internalMethod())
    describe("box.inLambda", b.inLambda()())
    describe("box.suspLambdaObj", runSusp(b.suspLambdaObj()))
    describe("box.suspLambdaLocal", runSusp(b.suspLambdaLocal()))
    describe("box.serialLambdaObj", b.serialLambdaObj()())
    describe("box.serialLambdaLocal", b.serialLambdaLocal()())
    b.serialLambdaTyped()(2).length
    describe("box.serialLambdaTyped", Box.serialTypedObj)
    describe("box.serialNested", b.serialNested()())
    describe("box.suspNestedIndy", runSusp(b.suspNestedIndy()))
    describe("box.suspSam", runSusp { b.suspSam().run() })
    describe("box.crossSusp", runSusp(b.crossSusp()))
    describe("box.crossSuspLocal", runSusp(b.crossSuspLocal()))
    describe("box.crossSuspCap", runSusp(b.crossSuspCap()))
    describe("box.crossSuspSam", runSusp { b.crossSuspSam().run() })
    describe("box.crossSuspObj", runSusp { b.crossSuspObj().go() })
    describe("box.crossSuspNested", runSusp(b.crossSuspNested()))
    describe("box.crossObjInSusp", runSusp(b.crossObjInSusp()))
    describe("box.inlineWrap", b.inlineWrap {}())
    describe("box.inlineWrapFwd", b.inlineWrapFwd {}())
    describe("box.inlineWrapDirectFwd", b.inlineWrapDirectFwd {}())
    describe("box.suspWrap", runSusp(b.suspWrap()))
    describe("box.serialWrap", b.serialWrap()())
    describeBookends("box.inlineWrapBookends", b.inlineWrapBookends {}())
    describe("box.wrapSuspDirect", runSusp(b.wrapSuspDirect()))
    describe("box.suspNestedObj", runSusp(b.suspNestedObj()))
    describe("box.inlDirect", b.inlDirect())
    describe("box.nested", b.nested())
    describe("box.susp", runSusp { b.susp() })
    describe("box.compMake", Box.compMake())
    describe("box.topExt", b.topExt())
}
