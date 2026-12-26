// A superclass, however far up and of a library too, implements an interface's property.
// FILE: lib/Library.kt
package lib

interface Named { val name: CharSequence }

open class Base {
    open val name: String = "base"
    open val number: Int = 1
    open var state: String = "state"
}

open class Derived : Base()
// FILE: Main.kt
import lib.*

interface Titled { val title: CharSequence }
interface Counted { val number: Any }
interface Stated { var state: String }

open class Top<T>(open val title: String, var state: T)
open class Middle(title: String) : Top<String>(title, "s")
class Own(title: String) : Middle(title), Titled, Stated {
    fun both() = title.uppercase() + super.title
}

class Library : Derived(), Named, Counted, Stated {
    fun both() = name.uppercase() + super.name
}

open class Between : Derived()
class Further : Between(), Named, Stated {
    override var state: String
        get() = super.state + "!"
        set(value) { super.state = value + "?" }
}

fun main() {
    val own = Own("own")
    println(own.title.uppercase() + (own as Titled).title + own.both())
    (own as Stated).state += "t"
    println(own.state)
    val library = Library()
    println(library.name.uppercase() + (library as Named).name + library.both())
    println(library.number + 1)
    println((library as Counted).number)
    (library as Stated).state += "x"
    println(library.state + Library::name.get(library).uppercase())
    val further = Further()
    println((further as Named).name)
    (further as Stated).state = "y"
    println(further.state)
    println((object : Middle("o"), Titled {} as Titled).title)
}
