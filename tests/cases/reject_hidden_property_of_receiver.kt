// REJECT: unresolved reference: hidden
// Nor without naming its object, inside a lambda with receiver.
class A {
    @Deprecated("", level = DeprecationLevel.HIDDEN) val hidden: Int = 1
}
fun main() = println(with(A()) { hidden })
