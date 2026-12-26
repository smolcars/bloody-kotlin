// REJECT: cannot weaken access privilege 'protected' for 'call' in 'Base'
// An extension is a member like any other here.
interface Called { fun String.call(): String }

open class Base { protected fun String.call(): String = this }

class Child : Base(), Called

fun main() {
    with(Child() as Called) { println("a".call()) }
}
