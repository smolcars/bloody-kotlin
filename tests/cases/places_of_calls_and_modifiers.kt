// CASE: suppressed errors at a modifier before the annotation
// NAMES:
fun f(vararg @Suppress("MULTIPLE_VARARG_PARAMETERS") a: Int, @Suppress("MULTIPLE_VARARG_PARAMETERS") vararg b: String) = a.size
class S { constructor(vararg @Suppress("MULTIPLE_VARARG_PARAMETERS") a: Int, vararg @Suppress("MULTIPLE_VARARG_PARAMETERS") b: String) }
class T(vararg @Suppress("MULTIPLE_VARARG_PARAMETERS") a: Int, vararg @Suppress("MULTIPLE_VARARG_PARAMETERS") b: String)
fun g() { fun h(vararg @Suppress("MULTIPLE_VARARG_PARAMETERS") a: Int, vararg @Suppress("MULTIPLE_VARARG_PARAMETERS") b: String) = a.size }
fun k(vararg @Suppress("X") a: Int, vararg b: String) = a.size
fun m(@Suppress("NOTHING_TO_INLINE") noinline a: Int) = a

// CASE: references to properties with context parameters
// NAMES:
context(_: String) val p: Int get() = 1
context(_: String) fun g() {
    val x = ::p
}
class A(val s: String) { context(_: Int) val q: Int get() = 1; context(_: Int) val <T> List<T>.r: Int get() = 1 }
fun h() {
    val y: String = A("e ").q
    A("e").q
    p
    with(1) { val z: String = A("").q }
    val w = listOf(1).p + p
}
val u = A("").q

// CASE: interfaces that are called
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
interface Foo
class A : Foo, Foo()
class B : Foo()
fun o() { object : Foo, Foo() {} }
fun f() { class L : Foo, Foo(); class M : Foo(1) }
fun g() { Foo(); val x = Foo(1) }
class E : Foo(1), Foo()

// CASE: unsafe calls of overloads
// NAMES:
class B { fun f(x: Boolean) = 0; fun f(y: String) = 0; fun g(x: Int) = 0; fun h() = 0; fun h(x: Int) = 0 }
fun t(b: B?) { b.f() }
fun u(b: B?) { b.f(1, 2) }
fun v(b: B?) { (b).f() }
fun w(b: B?) { b
  .f() }
fun x(b: B?) { b.g() }
fun y(b: B?) { b.g("") }
fun z(b: B?) { b.h() }
fun z2(b: B?) { b.h("") }
fun z3(b: B?) { b?.h("") }
fun B.k(x: Boolean) = 0
fun B.k(x: String) = 0
fun z4(b: B?) { b.k(1) }
fun z5(b: B?) { b.length }

// CASE: calls of functions in parentheses
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun h() { (fun(x: Int) = x)(); ({ x: Int -> x })() }
fun i(f: (Int) -> Int, h: H) { (f)(); ((f))(); (h.f)(1); (((fun(x: Int) = x)))(); ({ x: Int -> x })(1, 2); { x: Int -> x }() }
fun j() { val s: String = ({ x: Int -> x })(1); ({ x: Int -> x })(""); (({ x: Int -> x }))() }
fun k(): String { return ({ x: Int -> x })(1) }
class H(val f: (Int) -> Int)
fun t(f: Int.(Int) -> Int) { 1.f(p = 2) }
fun t2(f: Int.(Int, Int) -> Int) { 1.f(2, p = 2) }

// CASE: type parameters of objects and labels of super
// NAMES:
object `a b`<T>
object Ü<T>
object   S  <T>
class C {
    companion object<T>
}
class D { companion object N <T> }
interface I { fun f() {} }
interface J { fun f() {} }
class K : I, J { override fun f() { super<I>@B.f(); super@B.f(); super<I>@K.f() } }
class Out { class In { private class P; class R } ; private class Q { class V } }
val a1: Out.Q? = null
val a2: Out.In.P? = null
val a3: Out.Q.V? = null
val a4: List<Out.Q.V>? = null
