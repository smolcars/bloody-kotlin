// CASE: bound of a platform type
open class Base
class Derived : Base()
class Request(val type: Class<out Base>) {
    constructor(other: String): this(Base::class.java)
}
fun request(type: Class<out Derived?>) = Request(type)
fun main() { check(request(Derived::class.java).type == Derived::class.java) }
// CASE: invariant
// REJECT: type mismatch
class Wrapper<T>
fun nullable(type: Class<String?>): Class<out String> = type
fun unrelated(type: Class<out String?>): Class<out Number> = type
fun kotlinOnly(type: Wrapper<out String?>): Wrapper<out String> = type
