// The KType of Nothing names Nothing, not java.lang.Void, which is its class in Java.
// FILE: lib/lib.kt
package lib
import kotlin.reflect.typeOf
inline fun <reified T> type() = typeOf<T>()
inline fun <reified T> listType() = typeOf<List<T>>()
inline fun <reified T> lazyType() = lazy { typeOf<Map<T, T?>>() }
// FILE: Main.kt
import kotlin.reflect.typeOf
import lib.*

inline fun <reified T> own() = typeOf<Pair<T, T?>>()

fun main() {
    println("${typeOf<Nothing?>()} ${typeOf<List<Nothing>>()} ${typeOf<Map<String, Nothing?>>()}")
    println("${type<Nothing?>()} ${type<List<Nothing>>()} ${listType<Nothing?>()} ${lazyType<Nothing?>().value} ${own<Nothing?>()}")
    println("${typeOf<Void?>()} ${typeOf<List<Void>>()} ${typeOf<Nothing?>() == typeOf<Void?>()} ${typeOf<() -> Nothing>()}")
    println("${type<Nothing?>() == typeOf<Nothing?>()} ${typeOf<Nothing?>().isMarkedNullable} ${typeOf<Nothing?>().classifier == Void::class}")
}
