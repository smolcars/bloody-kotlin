// A context parameter of a value class is part of the name's hash, before the
// receiver.
// FILE: lib/lib.kt
@JvmInline value class U(val s: String)
class Ctx(val n: Int)
context(u: U) fun a(x: Int) = u.s + x
context(u: U) fun String.b(x: U) = this + u.s + x.s
context(c: Ctx) fun String.c(x: U) = this + c.n + x.s
context(c: Ctx) fun c2(x: U) = "" + c.n + x.s
context(u: U, c: Ctx) fun U.d(x: Int) = this.s + u.s + x + c.n
context(u: U) suspend fun e(x: Int) = u.s + x
context(u: U) val p: String get() = u.s
context(u: U) var q: U
    get() = u
    set(v) { println(v.s + u.s) }
context(c: Ctx) var U.r: U
    get() = U(s + c.n)
    set(v) { println(v.s + c.n) }
var U.r2: U
    get() = this
    set(v) { println(v.s) }
context(u: U?) fun n(x: Int) = "${u?.s}$x"
class K(val k: Int) {
    context(u: U) fun a(x: Int) = u.s + x + k
    context(c: Ctx) fun ret(x: Int) = U("$x${c.n}")
    context(u: U) val p: String get() = u.s + k
    context(u: U) var q: U
        get() = u
        set(v) { println(v.s + u.s) }
    context(u: U) var w: Int
        get() = 1
        set(v) { println(u.s + v) }
    context(c: Ctx) var U.r: U
        get() = U(s + c.n)
        set(v) { println(v.s + c.n) }
    var U.r2: U
        get() = this
        set(v) { println(v.s) }
    var U.r3: Int
        get() = 1
        set(v) { println(v) }
    val U.r4: Int get() = 1
}
interface I {
    context(u: U) val i: Int
    context(u: U) var j: U
    context(c: Ctx) val k: U
    context(u: U) val d: Int get() = 9
}
abstract class A { context(u: U) abstract val i: Int }
fun use(i: I) = context(U("lib"), Ctx(3)) { i.j = U("z"); "${i.i} ${i.j.s} ${i.k.s} ${i.d}" }
// FILE: lib/names.kt
fun names(c: Class<*>) = c.declaredMethods.map { it.toString() }.sorted().forEach(::println)
// FILE: Main.kt
class C : A(), I {
    context(u: U) override val i: Int get() = u.s.length
    context(u: U) override var j: U
        get() = u
        set(v) { println(v.s + u.s) }
    context(c: Ctx) override val k: U get() = U("${c.n}")
}
fun main() {
    names(Class.forName("LibKt"))
    names(K::class.java)
    names(I::class.java)
    names(A::class.java)
    names(C::class.java)
    println(use(C()))
    context(U("u"), Ctx(1)) {
        println(a(1) + "s".b(U("x")) + "s".c(U("y")) + c2(U("z")) + U("w").d(3) + p + q.s + n(1))
        q = U("1")
        U("t").r = U("2")
        println(U("t").r.s)
        with(K(4)) {
            println(a(1) + ret(2).s + p + q.s)
            q = U("3")
            w = 5
            println(w)
            U("t").r = U("6")
            println(U("t").r.s)
        }
    }
}
