// FILE: lib/Lib.kt
package lib
import kotlin.reflect.typeOf

// Classes whose names look like those of a lambda's objects are copied with it, as kotlinc does.
class `LibKt$shared$1$2$3`
class `LibKt$shared$1$2` { fun get(): Any = `LibKt$shared$1$2$3`() }
inline fun <reified T> shared(): () -> List<Any> = {
    val x = `LibKt$shared$1$2`().get()
    val y = `LibKt$shared$1$2$3`()
    listOf(x, y, x is T)
}
// The number isn't one that kotlinc gives an object.
class `LibKt$long$1$9223372036854775808`
inline fun <reified T> long(): () -> Any = { if ("a" is T) `LibKt$long$1$9223372036854775808`() else "no" }

class `Item🚲`
interface Action { fun run(x: `Item🚲`, flag: Boolean): Any }
inline fun <reified T> typed(): Action = object : Action {
    override fun run(x: `Item🚲`, flag: Boolean): Any {
        val type = typeOf<T>()
        if (flag) return type
        return x
    }
}
// FILE: Main.kt
import lib.*
fun main() {
    val v = shared<String>()()
    println("${v[0].javaClass == v[1].javaClass} ${v[2]}")
    println(long<String>()() is `LibKt$long$1$9223372036854775808`)
    println(typed<String>().run(`Item🚲`(), true).toString().substringBefore(" "))
}
