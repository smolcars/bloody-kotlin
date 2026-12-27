// REJECT: 7:31: unresolved reference: y
// kotlinc also reports the name after `::` if `super@Derived` has type arguments.
// The type arguments of `Unit` make the compiler read this file with its second parser.
open class Base { open fun y() {} }

class Derived : Base() {
    fun last() = println(Unit<Int>)
    fun f() { super@Derived<X>::y }
}
