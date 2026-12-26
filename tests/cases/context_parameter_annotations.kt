// The annotations of a receiver and of parameters stay on them after context
// parameters, on every method for the member, and bridges pass the context on.
// FILE: lib/lib.kt
annotation class A(val s: String)
class Ctx(val n: Int)
interface I<T> {
    context(c: Ctx) fun f(@A("ip") x: T): T
    context(c: Ctx) fun @receiver:A("ir") String.g(@A("ip2") x: T): T = x
    context(c: Ctx) var p: T
    context(c: Ctx) var @receiver:A("rr") String.q: T
        @A("ig") get() = f(TODO())
        set(@A("iv") v) { println("$this ${f(v)}") }
}
open class B : I<String> {
    context(c: Ctx) @A("m") @Throws(java.io.IOException::class) override fun f(@A("fp") x: String): String = x + c.n
    context(c: Ctx) override fun @receiver:A("r") String.g(@A("gp") x: String): String = this + x + c.n
    context(c: Ctx) @get:A("g") @set:A("s") @setparam:A("sp") override var p: String
        get() = "p${c.n}"
        set(v) { println("p $v ${c.n}") }
    context(c: Ctx) override var @receiver:A("qr") String.q: String
        @A("qg") get() = this + c.n
        @A("qs") set(@A("qv") v) { println("$this $v ${c.n}") }
}
@JvmInline value class V(val s: String) : I<String> {
    context(c: Ctx) @A("vf") override fun f(@A("fp") x: String): String = x + s + c.n
    context(c: Ctx) override var p: String
        @A("vg") get() = s + c.n
        set(@A("vv") v) { println("$s $v ${c.n}") }
    context(c: Ctx) fun @receiver:A("vr") String.h(@A("hp") x: V) = this + x.s + s + c.n
}
class J {
    companion object {
        context(c: Ctx) @JvmStatic @JvmOverloads fun @receiver:A("jr") String.o(@A("a") a: Int, @A("b") b: Int = 1, @A("c") d: Int = 2) {}
        context(c: Ctx) @JvmStatic var @receiver:A("sr") String.sp: Int
            @A("sg") get() = 1
            @A("ss") set(@A("sv") v) {}
    }
}
context(c: Ctx) var @receiver:A("tr") String.tp: Int
    @A("tg") get() = 1
    @A("ts") set(@A("tv") v) {}
context(c: Ctx) @setparam:A("tu") var tq: Int
    get() = 1
    set(v) {}
context(c: Ctx) suspend fun @receiver:A("sfr") String.sf(@A("sfp") x: Int, @A("sfq") y: String) {}
// FILE: Main.kt
fun names(c: Class<*>) = c.declaredMethods.map { m ->
    "$m ${m.annotations.toList()} ${m.parameterAnnotations.map { it.toList() }}"
}.sorted().forEach(::println)

fun <T> use(i: I<T>, x: T) = context(Ctx(3)) {
    i.p = x
    println("${i.p} ${i.f(x)}")
    with(i) {
        println("r".g(x))
        "r".q = x
    }
}

fun main() {
    listOf(I::class.java, B::class.java, V::class.java, J::class.java, J.Companion::class.java, Class.forName("LibKt")).forEach(::names)
    use(B(), "x")
    use(V("v"), "y")
    context(Ctx(4)) {
        with<I<String>, Unit>(B()) { println("s".q) }
        with(V("w")) { println("s".h(V("z"))) }
    }
}
