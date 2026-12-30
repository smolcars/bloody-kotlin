// Function values that don't fit a functional interface once its type arguments are known, or that the call gives them.
// CASE: a parameter of a type parameter
// REJECT: type mismatch
fun interface PO<T> { fun run(t: T): String }
fun <T> oo(t: T, p: PO<T>): String = p.run(t)
fun main() {
    val f: (String) -> String = { it + it.length }
    println(PO<Any>(f).run(1))
    oo(1, f)
}
// CASE: a receiver of a type parameter
// REJECT: type mismatch
fun interface PR<T> { fun T.run(): String }
fun <T> r(t: T, p: PR<T>) {}
fun main() {
    val f: (String) -> String = { it + it.length }
    val e: String.() -> String = { this }
    println(PR<Any>(f))
    println(PR<Int>(e))
    println(PR<String?>(e))
    r(1, e)
    r(null, e)
}
// CASE: suspend functions
// REJECT: type mismatch
fun interface PO<T> { suspend fun run(t: T): String }
fun interface PR<T> { suspend fun T.run(): String }
fun <T> oo(t: T, p: PO<T>) {}
fun <T> r(t: T, p: PR<T>) {}
fun main() {
    val f: suspend (String) -> String = { it }
    val g: (String) -> String = { it }
    val e: suspend String.() -> String = { this }
    println(PO<Any>(f))
    println(PO<Any>(g))
    println(PR<Int>(e))
    println(PR<Any>(g))
    oo(1, f)
    oo(1, g)
    r(1, e)
    r(null, e)
}
// CASE: a context parameter of a type parameter
// REJECT: type mismatch
fun interface CT<T> { context(t: T) fun run(): String }
fun <T> r(t: T, p: CT<T>) {}
fun main() {
    val e: context(String) () -> String = { contextOf<String>() }
    println(CT<Int>(e))
    r(1, e)
    r(null, e)
}
// CASE: a result of a type parameter
// REJECT: type mismatch
fun interface PS<T> { fun run(): T }
fun main() {
    val f: () -> Any = { 1 }
    println(PS<String>(f))
}
// CASE: type arguments that the function and the interface can't share
// REJECT: type mismatch
// REJECT: cannot infer type
// REJECT: no context argument
// REJECT: not a subtype of Number
// REJECT: unresolved reference: nothing
// REJECT: no function 'run' takes
import kotlin.coroutines.*
fun interface F<T> { suspend fun run(t: T): T }
fun interface P<T> { fun run(t: T): T }
fun interface CT<T> { context(t: T) fun run(): String }
fun interface Q { fun run(s: String): String }
class C<T>(val v: String) { context(t: T) fun f(): String = "member$v$t" }
fun <T> f(t: T, f: F<T>) {}
fun q(q: Q) {}
fun <T> mk(): (T) -> T = { it }
fun <T> ik(): (Int) -> T = TODO()
fun <T> two(): (T, T) -> T = TODO()
fun <T : Number> num(): (T) -> T = { it }
fun <T> nmk(): ((T) -> T)? = null
fun <T> smk(): suspend (T) -> String = TODO()
fun main() {
    val g: (String) -> String = { it }
    val gi: (String) -> Int = { 1 }
    F(gi)
    f(1, g)
    f("a", gi)
    F<Int>(g)
    F<Int>(mk<String>())
    q(ik())
    q(two())
    q(num())
    q(nmk())
    q(smk())
    val x: Q = mk()
    val y: F<Int> = F(g)
    C<Int>("a").f()
    context("s") { C<Int>("a").f() }
    context(1) { CT<String> { "" }.run() }
    val h: (String) -> String = { it }
    if (h is Q) { val z: P<String> = h; h(1); h.run(1) }
    h as Q
    val i: Int = h
    h.nothing()
}
// CASE: a function that is an interface too, for overloads that take either
// REJECT: ambiguous call
fun interface P0 { fun run(s: String, a: Int): String }
fun over(f: (String, Int) -> String) = "function"
fun over(f: P0) = "interface"
class Both : (String, Int) -> String, P0 { override fun invoke(s: String, a: Int) = "i$s$a"
  override fun run(s: String, a: Int) = "r$s$a" }
fun main() {
    val f: (String, Int) -> String = Both()
    f as P0
    println(over(f))
}

// CASE: results of generic calls that are no functions for constructors of interfaces
// REJECT: type mismatch
// REJECT: cannot infer type
fun interface Mk { fun f(): Int }
fun interface C { fun f(s: String): Int }
fun <T> id(t: T): T = t
fun mo(): Mk = Mk { 1 }
fun <T> mk(): (T) -> String = { "$it" }
fun a() = Mk(mo())
fun b() = Mk(id(mo()))
fun c() = Mk(id { "s" })
fun d() = C(mk())
fun e() = C(id(3))
fun g() = Mk(null)
fun h() = Mk(id(null))
fun i() = Mk(id<Mk> { 1 })
fun k() = Runnable(id<Runnable> { })

// CASE: generic calls in others for suspend functions, whose type isn't known yet
// REJECT: cannot infer type
fun interface S<T> { suspend fun run(t: T): String }
fun <T> mk(): (T) -> String = { "mk:$it" }
fun <T> id(t: T): T = t
fun <T> ts(s: suspend (T) -> String): T? = null
val a: S<Int> = S(id(mk()))
val b = buildList { add(S(id(mk()))); add(S<Int> { "x" }) }
val c: Int? = ts(id(mk()))
val d: S<Int> = S<Int>(id(mk()))

// CASE: anonymous functions without the receiver or the context of an interface
// REJECT: type mismatch
fun interface PE { fun String.run(x: Int): Int }
fun interface PC { context(c: String) fun run(x: Int): Int }
fun a(p: PE) = 1
fun b(p: PC) = 1
val c = a(fun(x: Int) = 1)
val d = PE(fun(x: Int) = 1)
val e = b(fun(x: Int) = 1)
val g = PC(fun(x: Int) = 1)
val h = a(fun String.() = 1)
