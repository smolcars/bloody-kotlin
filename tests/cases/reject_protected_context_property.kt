// REJECT: cannot weaken access privilege 'protected' for 'name' in 'Base'
// So is a property with context parameters.
interface Named { context(s: String) val name: String }

open class Base { context(s: String) protected val name: String get() = s }

class Child : Base(), Named

fun main() {
    with("a") { println((Child() as Named).name) }
}
