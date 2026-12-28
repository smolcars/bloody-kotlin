// REJECT: cannot be applied to
// Nothing expects a Long to the right of ==, so 1 + 2 is an Int.

fun f(l: Long) = l == 1 + 2

fun main() = println(f(3L))
