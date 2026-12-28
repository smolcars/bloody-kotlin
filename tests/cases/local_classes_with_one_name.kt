// Several local classes of a name in one class or function, which each need a class file.
class K(n: Int = run { class A { fun go() = 8 }; A().go() }) {
    class A { fun go() = "nested" }
    val a = run { class A { fun go() = 1 }; A().go() }
    val b = run { class A { inner class B { fun go() = "two" } }; A().B().go() }
    init { run { class A { fun go() = 3.0 }; println(A().go()) } }
    constructor(s: String) : this(run { class A { fun go() = 10 }; A().go() }) { run { class A { fun go() = 'c' }; println(A().go() + s) } }
    val n = n
    fun f() {
        run { class A { fun go() = 5L }; println(A().go()) }
        class A { fun go() = "f" }
        println(A().go())
    }
    val c: Int get() { class A { fun go() = 7 }; return A().go() }
    val d by lazy { class A { fun go() = "lazy" }; A().go() }
    companion object { val e = run { class A { fun go() = "e" }; A().go() } }
}
val top = run { class A { fun go() = "top" }; A().go() }
val top2 = run { class A { fun go() = 22 }; A().go() }
fun g(n: Int = run { class A { fun go() = 9 }; A().go() }) {
    val l = { class A { fun go() = "l" }; A().go() }
    val o = object { val x = run { class A { fun go() = "o" }; A().go() }; val y = run { class A { fun go() = 'y' }; A().go() } }
    println("$n ${l()} ${o.x} ${o.y}")
}
enum class E(val n: Int) {
    X(run { class A { fun go() = 5 }; A().go() });
    class A { fun go() = 6 }
}
fun main() {
    println("${K().n} ${E.X.n} ${E.A().go()}")
    val k = K("!")
    println("${K.A().go()} ${k.n} ${k.a} ${k.b} ${k.c} ${k.d} ${K.e} $top $top2")
    k.f()
    g()
}
