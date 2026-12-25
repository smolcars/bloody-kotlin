import l.*

inline fun <reified A : Any, reified R : Any> local(): String {
    val x = object {
        inline fun <reified T : Any> own() = nameOf<T>() + nameOf<R>()
        inline fun plain(f: (String) -> String) = f(nameOf<R>())
        inline val property get() = nameOf<R>() + nameOf<A>()
        fun all() = listOf(own<A>(), own<Boolean>(), plain { it + nameOf<A>() }, property)
    }
    return "${x.all()} ${listOf(x.own<R>(), x.plain { nameOf<A>() + it }, x.property)}"
}
inline fun <reified R : Any> localLong() = local<R, Long>()
inline fun <reified R : Any> libraryLong() = library<R, Long>()

fun main() {
    println(local<Double, Int>())
    println(localLong<String>())
    println(library<Double, Int>())
    println(libraryLong<String>())
}
// FILE: lib/Lib.kt
package l
inline fun <reified T> nameOf(): String = T::class.java.simpleName
inline fun <reified A : Any, reified R : Any> library(): String {
    val x = object {
        inline fun plain(f: (String) -> String) = f(nameOf<R>())
        inline val property get() = nameOf<R>() + nameOf<A>()
        fun all() = listOf(plain { it + nameOf<A>() }, property)
    }
    return "${x.all()} ${listOf(x.plain { nameOf<A>() + it }, x.property)}"
}
