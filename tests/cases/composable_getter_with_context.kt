// PLUGIN: compose
// A composable getter keeps its name whatever value classes its context and receiver have.
// FILE: lib/lib.kt
package lib
import androidx.compose.runtime.Composable

@JvmInline value class U(val s: String)
interface I {
    context(u: U) @get:Composable val x: Int
    context(u: U) @get:Composable val y: U get() = u
    context(u: U) val plain: Int
    @get:Composable val U.ext: Int
}
@get:Composable val U.top: Int get() = 3
context(u: U) @get:Composable val topContext: Int get() = 3
class L : I {
    context(u: U) @get:Composable override val x: Int get() = u.s.length
    context(u: U) override val plain: Int get() = 1
    @get:Composable override val U.ext: Int get() = 2
}
// FILE: Main.kt
import lib.*
import androidx.compose.runtime.Composable

class C : I {
    context(u: U) @get:Composable override val x: Int get() = u.s.length
    context(u: U) override val plain: Int get() = 1
    @get:Composable override val U.ext: Int get() = 2
}

fun main() {
    for (c in listOf(I::class.java, L::class.java, C::class.java, Class.forName("lib.LibKt")))
        println(c.declaredMethods.filter { !it.isSynthetic }.map { it.name + it.parameterTypes.map { it.simpleName } }.sorted())
}
