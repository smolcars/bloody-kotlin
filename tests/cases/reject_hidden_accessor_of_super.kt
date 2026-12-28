// REJECT: unresolved reference
// `super` doesn't show an accessor of a visible property that is deprecated with level HIDDEN.
open class Base {
    @get:Deprecated("", level = DeprecationLevel.HIDDEN)
    open val x: Int = 1
    @set:Deprecated("", level = DeprecationLevel.HIDDEN)
    open var y: Int = 1
}
class Sub : Base() {
    fun read() = super.x
    fun write() { super.y = 2 }
}
fun main() { Sub().write(); println(Sub().read()) }
