// REJECT: unresolved reference: hidden
// A hidden override can't be read, nor the property it overrides through it.
open class A { open val hidden: Int = 1 }
class B : A() {
    @Deprecated("", level = DeprecationLevel.HIDDEN) override val hidden: Int = 2
}
fun main() = println(B().hidden)
