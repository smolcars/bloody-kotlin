// The classes of objects in inline functions name the reified type arguments in their signatures, which reflection reads.
import l.*
import java.lang.reflect.ParameterizedType

abstract class Token<T> { fun type() = (javaClass.genericSuperclass as ParameterizedType).actualTypeArguments[0].toString() }
inline fun <reified T> token() = object : Token<T>() {}
inline fun <reified S> listToken() = token<List<S>>()
inline fun <reified S> sameToken() = token<S>()
inline fun <reified T, reified S> pair() = object : Token<Map<in T, Array<S>>>() {}
inline fun <reified T> withDefault(token: Token<T> = object : Token<T>() {}) = token.type()
inline fun <reified T> Any.extension(crossinline text: () -> String) = object : Token<List<T>>() { override fun toString() = "$this@extension ${text()}" }
inline fun <reified T> members(first: T): Any = object : Two<T, Int> {
    val field: List<T>? = null
    fun plain(count: Int, value: T, size: Long, other: T): List<T>? = null
    fun <U : T> bound(value: U): Two<in T, out U>? = null
    fun <T> own(count: Int, value: T): List<T>? = null
}
inline fun <reified T> nested() = object : Token<T>() {
    fun deeper() = object : Token<Array<T>>() {}.type()
    inline fun <reified S> further() = object : Token<Map<T, S>>() {}.type()
    override fun toString() = listOf(type(), deeper(), further<Long>(), further<T>()).toString()
}
inline fun <reified T> sameName() = token<List<T>>()
inline fun <reified T> sameNameAgain() = sameName<Map<String, T>>()
interface Reads<in T> { fun read(a: @UnsafeVariance T) {} }
interface Makes<out T> { fun make(): T? = null }
inline fun <reified A, reified B> both(): Any = object : Reads<A>, Makes<List<B?>> {}
inline fun <reified T : Any> made(): Any = object : Token<T>() {}.type()
inline fun <reified T : Any> injected(): Lazy<Any> = lazy { made<T>() }
inline fun <reified T : Any> injectedOnce(): Lazy<Any> = lazy(LazyThreadSafetyMode.NONE) { made<List<T>>() }
inline fun <reified T> returned(): () -> String = { token<Array<T>>().type() }
inline fun <reified T> captured(value: T): (String) -> String = { object : Token<Pair<T, String>>() { override fun toString() = "$value $it ${type()}" }.toString() }
interface Factory { fun <T> create(value: T): Token<T> }
inline fun <reified T> hiddenByMember() = object : Factory { override fun <T> create(value: T): Token<T> = object : Token<T>() { val field: List<T>? = null } }
interface Maker { fun make(): Any }
inline fun <reified T> hiddenByInner() = object : Maker {
    inner class In<T>(val x: T) { fun list(): Map<T, Int>? = null }
    override fun make(): Any = In(1)
}
class Holder<T> { inline fun held(crossinline text: () -> String): Token<T> = object : Token<T>() { override fun toString() = text() + type() } }
inline fun <reified T> hiddenByClass(holder: Holder<Int>): Any = holder.held { object : Token<T>() {}.type() }
inline fun <reified T> hiddenByClassLater(holder: Holder<Int>): () -> Any = { holder.held { object : Token<T>() {}.type() } }
class Screen {
    val first by injected<String>()
    val second by injected<Map<String, Int>>()
    val third by injectedOnce<Long>()
}
fun shown(a: Any) = "${a.javaClass.genericInterfaces.toList()} ${a.javaClass.declaredFields.filter { it.name == "field" }.map { it.genericType }} ${a.javaClass.declaredMethods.map { it.toGenericString().substringAfter("public ") }.sorted()}"

fun main() {
    println(token<String>().type()); println(token<Int>().type()); println(token<UInt>().type()); println(token<IntArray>().type()); println(token<List<Int>>().type()); println(token<(Int) -> String>().type())
    println(listToken<String>().type()); println(sameToken<Long>().type()); println(sameToken<Map<String, *>>().type()); println(pair<Int, String>().type())
    println(withDefault<String>()); println(1.extension<Char> { "x" }.type())
    println(shown(members("s"))); println(shown(members(1)))
    println(nested<Byte>()); println(nested<List<String>>())
    println({ token<Set<String>>().type() }()); println(shown(libraryMembers("s"))); println(libraryForward<String>()); println(libraryList<Int>())
    println(sameName<Int>().type()); println(sameNameAgain<Char>().type()); println(librarySameName<Int>()); println(librarySameNameAgain<Char>())
    println(token<String?>().type()); println(token<Int?>().type()); println(token<Class<out Number>>().type()); println(token<Comparable<in Int>>().type())
    println(shown(both<Int, String>())); println(shown(both<List<*>, Int>())); println(shown(libraryBoth<Int, String>()))
    println(listOf(Screen().first, Screen().second, Screen().third)); val local by injected<Set<Byte>>(); val other by libraryInjected<Short>(); println("$local $other")
    println(returned<String>()()); println(captured(5)("a"))
    val made = hiddenByMember<String>().create(1); println("${made.type()} ${made.javaClass.declaredFields.map { it.genericType }}")
    val inner = hiddenByInner<String>().make().javaClass; println("${inner.declaredFields.map { it.genericType }.filter { "$it" == "T" }} ${inner.declaredMethods.map { "${it.genericReturnType}" }.sorted()} ${inner.declaredConstructors.map { it.toGenericString().substringAfter("(") }}")
    println(hiddenByClass<String>(Holder<Int>())); println(hiddenByClassLater<String>(Holder<Int>())())
}
// FILE: lib/l.kt
package l

import java.lang.reflect.ParameterizedType

interface Two<A, B>
abstract class LibraryToken<T> { fun type() = (javaClass.genericSuperclass as ParameterizedType).actualTypeArguments[0].toString() }
inline fun <reified T> libraryToken() = object : LibraryToken<T>() {}
inline fun <reified S> libraryForward() = libraryToken<S>().type()
inline fun <reified S> libraryList() = libraryToken<List<S>>().type()
inline fun <reified T> libraryMembers(first: T): Any = object : Two<T, Int> {
    fun plain(count: Int, value: T, size: Long, other: T): List<T>? = null
    fun <T> own(count: Int, value: T): List<T>? = null
}
inline fun <reified T> librarySameName() = libraryToken<List<T>>().type()
inline fun <reified T> librarySameNameAgain() = librarySameName<Map<String, T>>()
interface LibraryMakes<out T> { fun make(): T? = null }
inline fun <reified A, reified B> libraryBoth(): Any = object : Two<A, B>, LibraryMakes<List<B?>> {}
inline fun <reified T : Any> libraryInjected(): Lazy<Any> = lazy { libraryToken<T>().type() }
