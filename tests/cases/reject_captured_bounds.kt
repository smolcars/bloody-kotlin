// REJECT: type mismatch
// REJECT: which needs a receiver of type Open<T>
// REJECT: none of
// The capture of a projection is only what the bounds of the class and of the projection say, and nothing but itself is below that of an `out`.
import kotlin.reflect.KClass
class Box<T : Any>(val value: T)
class Open<T>(var value: T)
class Num<T : Number>(val value: T)
class Sorted<T : Comparable<T>>(val x: T)
fun <T : Any> open(x: Open<T>): T = x.value
fun <T : Any> two(type: KClass<T>): T? = null
fun <T : Any> two(type: Class<T>): String? = null
fun <T : Any> list(type: KClass<T>, all: List<T>): T? = null
fun <T : Any> list(type: Class<T>, all: List<T>): T? = null
fun <T : Any> open2(x: Open<T>): T = x.value
fun <T : Any> open2(x: Box<T>): T = x.value
fun <T : Any> give(type: KClass<T>, t: T): T = t
fun <T : Any> give(type: Class<T>, t: T): T = t
fun <T : Any> kindOf(x: KClass<T>, y: T): Int = 1
fun <T : Any> kindOrNull(x: KClass<T>, y: T?): Int = 1
fun <T : Number> num(x: Open<T>): Int = 1
fun <T : Number> numOf(x: Num<T>): Int = 1
fun <T> any(x: Open<T>): Int = 1
fun <T : Any> boxed(x: Box<T>): Int = 1
fun <T : Comparable<T>> least(x: Open<T>): Int = 1
fun <T : Comparable<T>> sorted(x: Sorted<T>): Int = 2
fun <T : Any> Open<T>.ext(): Int = 2
fun <T : Any> array(x: Array<T>): Int = x.size
fun <T> same(c: Class<T>): Class<T> = c
fun <E : Enum<E>> names(c: Class<E>): Int = c.enumConstants.size
fun <T : Any> of(c: Class<T>): String = c.name
fun <T : CharSequence> chars(c: Class<T>): String = c.name
fun <T> pick(x: Open<T>, all: List<T>) = all.size
fun <T> last(all: List<T>, x: Open<T>) = all.size
fun a(x: Open<*>) = open(x).toString()
fun b(x: Open<out Comparable<Int>>) = least(x)
fun c(x: Open<*>) = least(x)
fun d(x: Open<out String?>) = x.ext()
fun <T> e(x: Open<out T>) = x.ext()
fun f(x: Open<*>) = x.ext()
fun g(x: Array<out String?>) = array(x)
fun h(x: Array<*>) = array(x)
fun i(x: Open<out Number?>) = num(x)
fun j(x: Open<in Int>) = num(x)
fun k(x: Num<out Any>) = numOf(x)
fun <T> l(type: Class<in T>, t: T) = kindOf(type.kotlin, t)
fun <T> m(type: Class<out T>, t: T & Any): Any = give(type.kotlin, t)
fun n(x: Open<out String?>): String = open2(x)
fun o(x: Open<*>): Any = open2(x)
fun p(x: Open<in String>): Any = open2(x)
fun <T> q(type: Class<T>): T? = two(type.kotlin)
fun <T> r(type: Class<out T>, all: List<T>): T? = list(type.kotlin, all)
fun <T : Any> s(type: Class<out T>, all: List<T>): T? = list(type.kotlin, all)
fun <T> t(type: Class<out T>, all: List<T & Any>): T? = list(type.kotlin, all)
fun u(x: Open<out Number>, all: List<Number>) = pick(x, all)
fun v(x: Open<out Number>, all: List<Int>) = pick(x, all)
fun <T> w(x: Open<out T>, all: List<T>) = pick(x, all)
fun x(x: Open<in Number>, all: List<*>) = pick(x, all)
fun y(x: Open<in Int>, all: List<Number>) = last(all, x)
fun z(c: Class<*>) = names(c)
fun aa(d: Class<in String>) = chars(d)
fun <T : Any> anyRef(x: java.util.concurrent.atomic.AtomicReference<T>, y: T): Int = 1
fun <T> bb(x: java.util.concurrent.atomic.AtomicReference<in T>, t: T) = anyRef(x, t)
fun cc(x: java.util.concurrent.atomic.AtomicReference<in String?>, t: String?) = anyRef(x, t)
fun main() {}
