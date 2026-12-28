// REJECT: 7:33: unresolved reference: y
// kotlinc also reports the name after `::` if `super@Derived` has type arguments.
// The old parser couldn't read the type arguments of `Unit`.
open class Base { open fun y() {} }

class Derived : Base() {
    fun last() = println(Unit<Int>)
    fun f() { super@Derived<X>::y }
}
