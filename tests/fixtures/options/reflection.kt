import kotlin.reflect.*
fun <R> Any.call(vararg args: Any?): R = TODO()
fun foo(action: (Int) -> Unit) {}
class C(val p: Int) { fun m() {} }
val q = 1
fun t1() { ::foo.call<Unit>(1) }
fun t2() = ::foo.name
fun t3(k: KClass<*>) = k.simpleName
fun t4() = C::p.get(C(1))
fun t5() = ::q.get()
fun t6(x: Any) = x::class
fun t7(k: KCallable<Int>) = k.call<Int>()
fun t8(k: KProperty1<C, Int>) = k.getter
fun t9(t: KType) = t.arguments
fun t10() = C::m.parameters
fun t11(v: KVariance) = v == KVariance.IN
fun t12(f: KFunction<Int>) = f.isSuspend
fun t13() { ::foo.call(1) }
