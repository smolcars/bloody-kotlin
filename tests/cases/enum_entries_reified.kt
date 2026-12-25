import kotlin.enums.*
import java.util.concurrent.TimeUnit
import l.*
enum class E { A, B }
inline fun <reified T : Enum<T>> own() = enumEntries<T>()
inline fun <reified T : Enum<T>> lambda() = { enumEntries<T>().size }
fun main() {
    println(enumEntries<E>()); println(enumEntries<TimeUnit>().size); println(own<E>()); println(own<TimeUnit>().size); println(lambda<E>()())
    println(lib<E>()); println(lib<TimeUnit>()); println(libLambda<E>()()); println(libLambda<TimeUnit>()()); println(libObject<E>())
}
// FILE: lib/Lib.kt
package l
import kotlin.enums.enumEntries
inline fun <reified T : Enum<T>> lib() = enumEntries<T>().toString()
inline fun <reified T : Enum<T>> libLambda(): () -> Any = { enumEntries<T>().last() }
inline fun <reified T : Enum<T>> libObject(): Any = object { val all = enumEntries<T>(); override fun toString() = "" + all + enumEntries<T>().size }
