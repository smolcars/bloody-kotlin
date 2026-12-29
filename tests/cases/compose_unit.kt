// PLUGIN: compose
// `Unit?` is stable, as every object is.
import androidx.compose.runtime.Composable
import l.*

class Optional(val saved: Unit?)
class Several(val saved: Unit?, val pair: Pair<Unit?, Int>, val plain: Unit)
class InList(val list: List<Unit?>)

@Composable fun Takes(saved: Unit?, plain: Unit, other: Int) { Shows(saved) }
@Composable fun Shows(saved: Unit?, optional: Optional = Optional(saved)) {}
@Composable fun Defaults(plain: Unit = Unit, saved: Unit? = plain, other: Unit = plain) { Takes(saved, other, 1) }
@Composable fun gives(saved: Unit?): Unit? = saved
@Composable fun <T : Unit?> Generic(saved: T, content: @Composable (T) -> Unit) { content(saved) }

fun main() {
    for (c in listOf(Optional::class, Several::class, InList::class, LibOptional::class))
        println(c.simpleName + " " + try { c.java.getDeclaredField("\$stable").apply { isAccessible = true }.get(null) } catch (e: Throwable) { e.javaClass.simpleName })
}
// FILE: lib/L.kt
package l

class LibOptional(val saved: Unit?)
