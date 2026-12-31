// EnclosingMethod of objects and local classes declared in value class members and constructors matches kotlinc.
import kotlin.coroutines.*

interface Maker {
    fun ifaceMethod(): Any
}

@JvmInline value class Other(val s: String)
@JvmInline value class Inner(val n: Int)

class Ordinary(val x: Int) {
    fun make(): Any = object {}
    fun make(n: Int): Any = object {}
    fun make(o: Other): Any = object {}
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
    fun nested(): Any = object {
        fun inner(): Any = object {}
    }.inner()
    suspend fun susp(): Any = object {}
    constructor(a: Int, b: Int) : this(a + b) {
        secObj = object {}
    }
    init {
        initObj = object {}
    }
    companion object {
        var initObj: Any? = null
        var secObj: Any? = null
        var retValObj: Any? = null
        var setterObj: Any? = null
        var toStringObj: Any? = null
        fun compMake(): Any = object {}
    }
}

fun Box.topExt(): Any = object {}

fun describe(label: String, obj: Any?) {
    val c = obj!!.javaClass
    println("$label|${c.enclosingClass?.name}|${c.enclosingMethod}|${c.enclosingConstructor}")
}

fun main() {
    val o = Ordinary(1)
    describe("ord.make()", o.make())
    describe("ord.make(Int)", o.make(2))
    describe("ord.make(Other)", o.make(Other("a")))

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
    describe("box.nested", b.nested())
    var suspRes: Any? = null
    suspend { b.susp() }.startCoroutine(Continuation(EmptyCoroutineContext) { suspRes = it.getOrThrow() })
    describe("box.susp", suspRes)
    describe("box.compMake", Box.compMake())
    describe("box.topExt", b.topExt())
}
