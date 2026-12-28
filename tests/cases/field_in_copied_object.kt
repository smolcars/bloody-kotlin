// FILE: lib/Lib.kt
package l

interface F { fun x(): String }
inline fun obj(crossinline f: () -> String): F = object : F { override fun x() = f() }
// FILE: Main.kt
import l.*

inline fun own(crossinline f: () -> String): F = object : F { override fun x() = f() }

class Property {
    var w: String = ""
        get() = obj { field + "g" }.x()
        set(x) { field = obj { x + field }.x() }
    var o: String = ""
        get() = own { field + "g" }.x()
        set(x) { field = own { x + field }.x() }
}

fun main() {
    println(Property().run { w = "n"; w = "o"; o = "p"; o = "q"; w + o })
}
