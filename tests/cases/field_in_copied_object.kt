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
// The field of an object is static, in the object's class or in the one around a companion.
object Named {
    var s = "a"
        get() = obj { field.also { field += "!" } }.x()
        set(v) { field = obj { field + v }.x() }
    var l = 1L
        get() = own { field++; "" }.x().length + field
}
interface Around { companion object { var s = "b"; get() = obj { field.also { field += "?" } }.x() } }
class Holder {
    companion object {
        var s = "c"
            get() = obj { field.also { field += "." } }.x()
        private var d = 1
            get() = own { field += 2; "" }.x().length + field
        fun two() = d + d
    }
}

fun main() {
    Named.s = "z"
    println(listOf(Named.s, Named.s, Named.l, Named.l, Around.s, Around.s, Holder.s, Holder.s, Holder.two()))
    println(Property().run { w = "n"; w = "o"; o = "p"; o = "q"; w + o })
}
