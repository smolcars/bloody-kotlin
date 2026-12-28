// REJECT: unresolved reference: hidden
// Nor in the class that declares it.
class A {
    @Deprecated("", level = DeprecationLevel.HIDDEN) var hidden: Int = 1
    fun assign() { hidden = 2 }
}
fun main() = A().assign()
