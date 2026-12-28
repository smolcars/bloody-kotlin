// REJECT: cannot be applied to
// Nothing expects a ULong to the right of ==, so 1u is a UInt.

fun f(l: ULong) = l == 1u

fun main() = println(f(3uL))
