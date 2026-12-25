import l.*
enum class E { A, B }
enum class F { X }
fun <T> tr(f: () -> T): String = try { "" + f() } catch (e: Throwable) { e.javaClass.simpleName }
fun main() {
    println(tr { isT<String>(1) }); println(tr { isT<String?>(null) }); println(tr { isT<Array<String>>(arrayOf("a")) })
    println(tr { isN<String>(null) }); println(tr { asT<String>(1) }); println(tr { asT<String?>(null) }); println(tr { asT<String>(null) })
    println(tr { asN<String>(null) }); println(tr { safe<Int>("a") }); println(tr { safe<Int>(4) })
    println(tr { cls<Int>() }); println(tr { cls<Array<Int>>() }); println(tr { kcls<List<Int>>() })
    println(tr { arr<String>(2).javaClass }); println(tr { arrOf("a", "b").javaClass }); println(tr { arrN<Int>(3).javaClass })
    println(tr { names<E>() }); println(tr { named<E>("B") }); println(tr { named<F>("B") }); println(tr { ents<E>() }); println(tr { ents<F>().size })
    println(tr { vals<E>().size })
    println(tr { caught<IllegalStateException> { error("x") } })
    println(tr { lam<String>()(1) }); println(tr { lam<String>()("s") }); println(tr { obj<E>("A").run() })
    println(tr { arrCls<String>() }); println(tr { arrIs<String>(arrayOf("s")) }); println(tr { arrIs<Int>(arrayOf("s")) }); println(tr { arrLam<String>()() })
    println(tr { arr2<String>().javaClass })
    println(tr { mix<String, E>("B") })
}
// FILE: lib/Lib.kt
package l
import kotlin.enums.enumEntries
inline fun <reified T> isT(a: Any?) = a is T
inline fun <reified T> isN(a: Any?) = a is T?
inline fun <reified T> asT(a: Any?) = a as T
inline fun <reified T> asN(a: Any?) = a as T?
inline fun <reified T> safe(a: Any?) = a as? T
inline fun <reified T : Any> cls() = T::class.java
inline fun <reified T : Any> kcls() = T::class
inline fun <reified T> arr(n: Int) = arrayOfNulls<T>(n)
inline fun <reified T> arrOf(vararg x: T) = arrayOf(*x)
inline fun <reified T> arrN(n: Int) = Array<T?>(n) { null }
inline fun <reified T> arr2() = arrayOf<Array<T>>()
inline fun <reified T : Enum<T>> names() = enumValues<T>().joinToString { it.name }
inline fun <reified T : Enum<T>> vals() = enumValues<T>()
inline fun <reified T : Enum<T>> named(s: String) = enumValueOf<T>(s)
inline fun <reified T : Enum<T>> ents() = enumEntries<T>()
inline fun <reified X : Throwable> caught(f: () -> Unit) = try { f(); "none" } catch (e: X) { "got " + e.message }
inline fun <reified T> lam(): (Any?) -> String = { x -> "" + (x is T) + (x as? T) + isT<T>(x) }
interface Run { fun run(): String }
inline fun <reified T : Enum<T>> obj(s: String) = object : Run { override fun run() = "" + enumValueOf<T>(s) + enumValues<T>().size + enumEntries<T>() + T::class.java }
inline fun <reified T : Any> arrCls() = cls<Array<T>>()
inline fun <reified T> arrIs(a: Any?) = isT<Array<T>>(a)
inline fun <reified T : Any> arrLam(): () -> Any = { cls<Array<T>>() }
inline fun <reified A, reified B : Enum<B>> mix(s: String) = "" + isT<A>(s) + named<B>(s) + ents<B>() + isT<B>(s)
