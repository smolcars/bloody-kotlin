// REJECT: unresolved reference: hidden
// Nor can one that a constructor declares, inside a lambda with receiver.
class A(@Deprecated("", level = DeprecationLevel.HIDDEN) val hidden: Int)
fun main() = println(with(A(1)) { hidden })
