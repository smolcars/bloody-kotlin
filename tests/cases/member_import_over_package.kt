// A member imported from an object comes before the package's function of its name, also where
// the type of the call picks among the functions it is passed to.
package app
import lib.Color
import lib.Shades.Companion.shade
import lib.Palette.tint
import lib.mix
import java.lang.Integer.valueOf
fun shade(p: Int): Color = Color(2UL)
fun mix(p: Int): Color = Color(4UL)
fun String.mark(c: Color) = "color $c"
fun String.mark(n: Int) = "int $n"
fun paint(c: Color) = "color $c"
fun paint(n: Int) = "int $n"
fun main() {
    println("${Color(tint(5))} ${Color(shade(6))} ${Color(valueOf(7))} ${Color(mix(8))}")
    println("${paint(tint(5))} ${paint(shade(6))} ${paint(valueOf(7))} ${paint(mix(8))}")
    println("${"s".mark(tint(5))} ${"s".mark(shade(6))} ${"s".mark(valueOf(7))} ${"s".mark(mix(8))}")
}
// FILE: lib/Lib.kt
package lib
@JvmInline value class Color(val value: ULong)
fun Color(color: Int): Color = Color(color.toULong() shl 32)
fun Color(color: Long): Color = Color(color.toULong() shl 32)
fun mix(p: Int): Int = p
object Palette { fun tint(p: Int, dark: Boolean = false): Int = p }
class Shades { companion object { fun shade(p: Int): Int = p } }
// FILE: lib/App.kt
package app
import lib.Color
fun tint(p: Int): Color = Color(1UL)
fun valueOf(p: Int): Color = Color(3UL)
