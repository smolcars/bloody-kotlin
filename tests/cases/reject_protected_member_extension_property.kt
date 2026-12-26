// REJECT: cannot weaken access privilege 'protected' for
// So is an extension property.
interface Named { val String.name: String }

open class Base { protected val String.name: String get() = this }

class Child : Base(), Named

fun main() {
    with(Child() as Named) { println("a".name) }
}
