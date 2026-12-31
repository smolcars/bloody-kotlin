// Two properties of one supertype stay two, also where its type argument makes them the same.
// REJECT: ambigu
open class A<T> {
    val T.p get() = "generic"
    val String.p get() = "specific"
}
interface J
class B : A<String>(), J { fun f() = "x".p }
fun main() { println(B().f()) }
