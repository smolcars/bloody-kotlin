// REJECT: 4:34: unresolved reference: f
// `super` isn't a value, so kotlinc finds no `f` either.
open class B { open fun f() {} }
class C : B() {
    override fun f() { super<B>::f }
}

fun main() = C().f()
