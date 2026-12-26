// REJECT: cannot check for instance of erased type: C<U, T>
class C<T, U>(val v: T, val u: U) { fun f(o: Any) = o is C<U, T> }

fun main() = println(C(1, 2).f(1))
