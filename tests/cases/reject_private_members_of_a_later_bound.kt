// REJECT: it is private in
// The first bound of the class with a private member has to be that class: `Sub`, which comes first, doesn't inherit the members.
interface Outer {
    private fun secret() = "s"
    private val hidden get() = "h"
    fun <T> functionAfterCast(t: T): Any where T : Sub, T : Outer = if (t is Lower) t.secret() else 0
    fun <T> propertyAfterCast(t: T): Any where T : Sub, T : Outer = if (t is Lower) t.hidden else 0
    fun <T> function(t: T): Any where T : Sub, T : Outer = t.secret()
    fun <T> property(t: T): Any where T : Sub, T : Outer = t.hidden
    open class In {
        fun <T> propertyInSafeCall(t: T): Any? where T : Outer, T : In = if (t is LowerOuter) t?.hidden else 0
        fun <T> functionInSafeCall(t: T): Any? where T : Outer, T : In = if (t is LowerOuter) t?.secret() else 0
        fun <T> propertyOfLastBound(t: T): Any? where T : In, T : Outer = if (t is LowerOuter) t?.hidden else 0
    }
}
interface Sub : Outer
open class Lower
class LowerOuter : Outer.In(), Outer
