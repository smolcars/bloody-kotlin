import l.*
import kotlin.reflect.*
fun t(f: () -> Any?) = println(try { f() } catch (e: Throwable) { e.javaClass.name })
inline fun <reified S> via(a: Any?) = isT<Array<S>>(a)
inline fun <reified S> viaObj(a: Any?) = obj<Array<S>>().f(a)
inline fun <reified S : Any> viaCl() = cl<Array<S>>()
fun main() {
    val s = arrayOf("a")
    t { cl<Int>() }; t { mk<Int>().javaClass }; t { val a: Any? = asA<String>(s); a is Array<*> }; t { asA<Int>(null).size }; t { l<Int>()(s) }
    t { asA<String>(s).size }; t { saA<String>(s)?.size }; t { l<String>()(s) }; t { asN<Int>(null) }; t { asN<String>(s)?.size }
    t { via<Int>(s) }; t { via<String>(s) }; t { viaObj<Int>(s) }; t { viaObj<String>(s) }; t { viaCl<Int>() }; t { viaCl<Array<Int>>() }
    t { deep<Int>().javaClass }; t { deep<IntArray>().javaClass }; t { nested<Int>().javaClass }; t { nul<Int>().javaClass }
    t { ty<Int>() }; t { ty<String?>() }; t { arr2<String>(2).javaClass }; t { (try { throwIt<IllegalStateException>() } catch (e: Exception) { e }) }
}
// FILE: lib/Lib.kt
package l
import kotlin.reflect.*
inline fun <reified T> isT(a: Any?) = a is T
interface F { fun f(a: Any?): Any? }
inline fun <reified T> obj() = object : F { override fun f(a: Any?): Any? = "" + (a is T) + (a as? T != null) + arrayOfNulls<T>(1).javaClass + { b: Any? -> b is T }(a) }
inline fun <reified T : Any> cl() = Array<T>::class.java
inline fun <reified T> mk() = arrayOf<Array<T>>()
inline fun <reified T> asA(a: Any?) = a as Array<T>
inline fun <reified T> asN(a: Any?) = a as Array<T>?
inline fun <reified T> saA(a: Any?) = a as? Array<T>
inline fun <reified T : Any> l() = { a: Any? -> "" + (a as? Array<T>)?.size + cl<Array<T>>() + cl<T>() }
inline fun <reified T> deep() = arrayOf<Array<Array<T>>>()
inline fun <reified T> nested() = object { fun g() = arrayOfNulls<Array<T>>(1) }.g()
inline fun <reified T> nul() = arrayOfNulls<Array<T?>?>(1)
inline fun <reified T> ty() = typeOf<Array<T>>()
inline fun <reified T> arr2(n: Int) = Array(n) { arrayOfNulls<T>(n) }
inline fun <reified T : Throwable> throwIt(): String = try { throw IllegalStateException("x") } catch (e: Exception) { "" + (e is T) }
