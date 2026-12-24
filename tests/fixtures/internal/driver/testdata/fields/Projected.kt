open class Base
class Derived : Base()
class Request(val type: Class<out Base>) {
    constructor(other: String): this(Base::class.java)
}
fun request(type: Class<out Derived?>) = Request(type)
fun main() { check(request(Derived::class.java).type == Derived::class.java) }
