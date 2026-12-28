// REJECT: cycle in the inheritance hierarchy
open class A : A()

class B(a: A) : A by a

fun main() = println(B::class)
