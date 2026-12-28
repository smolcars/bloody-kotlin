// FILE: Lib.kt
package l

interface F { fun x(): String }
inline fun obj(crossinline f: () -> String): F = object : F { override fun x() = f() }
// FILE: Main.kt
import l.*

class Property {
    var w: String = ""
        get() = obj { field + "g" }.x()
        set(x) { field = obj { x + field }.x() }
}

fun main() {
    println(Property().run { w = "n"; w = "o"; w })
}
