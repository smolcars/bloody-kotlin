// REJECT: unresolved reference: hidden
// A member property that is deprecated with level HIDDEN can't be read from outside.
class A {
    @Deprecated("", level = DeprecationLevel.HIDDEN) val hidden: Int = 1
}
fun main() = println(A().hidden)
