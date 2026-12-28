// FILE: Main.kt
// Which class a name means, in headers of local, anonymous and inner classes too, and before a dot.
package names
import names.other.*
import names.hidden.Short

open class Base {
    protected open class P { override fun toString() = "Base.P" }
    protected class Int { override fun toString() = "Base.Int" }
    protected annotation class Mark
    private typealias Long = Box
    protected class Nested : Marker
    private class Float { companion object { val VALUE = 1 } }
}
interface Marker
annotation class Refers(val c: kotlin.reflect.KClass<out Marker>)
class P
class Secret
class Nested
annotation class Mark(val x: String)
class Box { companion object { val VALUE = 42 } }
class Outer {
    inner class Inner(@Refers(Nested::class) val x: String) : Base()
    fun f(): String {
        class Local : Base() {
            inner class Sub : P()
            fun p(): P = P()
            fun i(): Int = Int()
            private inner class Secret { override fun toString() = "Local.Secret" }
            private fun s(): Secret = Secret()
            fun all() = "${Sub()} ${p()} ${i()} ${s()}"
        }
        val o = object : Base() {
            @Mark fun p(): P = P()
            fun i(): Int = Int()
            fun all() = "${p()} ${i()}"
        }
        return Local().all() + " " + o.all()
    }
}
class Derived : Base() {
    val a = Long.MAX_VALUE
    val b = Byte.MAX_VALUE
    val c = Float.Companion.MAX_VALUE
    val d: Float.Companion = Float
    val e = Double.MAX_VALUE
}
val s: Short = 1
fun main() {
    println(Outer().f())
    val d = Derived()
    println("${d.a} ${d.b} ${d.c} ${d.c == d.d.MAX_VALUE} ${d.e} $s")
}
// FILE: Other.kt
package names.other
class Other { companion object { val VALUE = 42 } }
typealias Byte = Other
class Double { companion object { val VALUE = 42 } }
// FILE: Hidden.kt
package names.hidden
@Deprecated("", level = DeprecationLevel.HIDDEN)
class Short
