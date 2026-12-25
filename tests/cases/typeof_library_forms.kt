import l.*
import kotlin.reflect.*
inline fun <reified S> outer(): KType = mk<S>().f()
inline fun <reified S> outerL(): Holder = mk<List<S?>>()
inline fun <reified S> outerM(): List<KType> = nested<Map<String, S>>()()()
class G<T : Comparable<T>> { fun <U> t() = listOf(mk<List<U>>().f().toString(), mk<Map<T, U>>().f().toString()) }
fun main() {
    println(mk<String>().f()); println(mk<String?>().f()); println(mkN<Int>().f()); println(mkL<Int?>().f())
    println(mk<Map<in String, *>>().f()); println(mk<Map<out Number, MutableList<List<Array<Int>>>>>().f()); println(mk<IntArray>().f())
    println(two<Int, Set<Char>>()()); println(pass<Long>().f()); println(passL<Long>().f()); println(objs<UInt>().run()); println(objs<UInt>().toString())
    println(outer<List<Byte>>()); println(outerL<Short>().f()); println(outerM<Unit>())
    println(nested<Double>()()()); println(G<Int>().t<String>())
    println(mk<String?>().f() == typeOf<String?>()); println(mk<MutableList<*>>().f() == typeOf<MutableList<*>>())
    println(mix<String>("a")(1)); println(mix<Int>("a")(1)); println(again<Int>()("x")); println(again<String>()("x"))
}
// FILE: lib/Lib.kt
package l
import kotlin.reflect.*
class Holder(val f: () -> KType)
inline fun <reified T> mk() = Holder { typeOf<T>() }
inline fun <reified T> mkN() = Holder { typeOf<T?>() }
inline fun <reified T> mkL() = Holder { typeOf<Map<List<T>, Array<out T>>>() }
inline fun <reified A, reified B> two(): () -> List<KType> = { listOf(typeOf<A>(), typeOf<B>(), typeOf<Array<in A>>(), typeOf<A>()) }
inline fun <reified T> pass() = mk<T>()
inline fun <reified T> passL() = mk<List<T>>()
interface Run { fun run(): Any? }
inline fun <reified T> objs() = object : Run { val t = typeOf<T>(); override fun run() = listOf(t, typeOf<T?>()); override fun toString() = "o" + typeOf<Set<T>>() }
inline fun <reified T> nested(): () -> () -> List<KType> = { val t = typeOf<T>(); { listOf(t, typeOf<List<T>>()) } }
inline fun <reified T> mix(s: Any?): (Any?) -> String = { x -> "" + (x is T) + (s as? T) + typeOf<T>() + (null is T?) }
inline fun <reified T> asq(): (Any?) -> String = { x -> "" + (x as? T) + typeOf<T>() }
inline fun <reified T> again(): (Any?) -> String { val f = asq<List<T>>(); val g = asq<T>(); return { x -> f(x) + g(x) + (x as? T) } }
