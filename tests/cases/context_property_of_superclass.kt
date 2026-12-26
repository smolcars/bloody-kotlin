// A property with context parameters neither implements nor hides one without.
// FILE: lib/Library.kt
package lib

open class LibraryTop {
    open val name: String = "library"
    open var state: String = "state"
    open fun call(): String = "call"
}

open class LibraryMiddle : LibraryTop() {
    context(s: String) val name: String get() = "context $s"
    context(s: String) val state: String get() = "context $s"
    context(s: String) fun call(): String = "context $s"
}

open class LibraryBoth {
    context(s: String) val name: String get() = "context $s"
    val name: String get() = "plain"
}
// FILE: Main.kt
import lib.*

interface Named { val name: String }
interface Stated { var state: String }
interface Called { fun call(): String }
interface Inside { context(s: String) val name: String }

open class Top {
    open val name: String get() = "top"
    open var state: String = "state"
    open fun call(): String = "call"
}

open class Middle : Top() {
    context(s: String) val name: String get() = "context $s"
    context(s: String) val state: String get() = "context $s"
    context(s: String) fun call(): String = "context $s"
}

open class Both {
    context(s: String) val name: String get() = "context $s"
    val name: String get() = "plain"
}

class Own : Middle(), Named, Stated, Called
class Library : LibraryMiddle(), Named, Stated, Called
class OwnBoth : Both(), Named
class LibraryOfBoth : LibraryBoth(), Named
open class Above { context(s: String) val name: String get() = "above $s" }
open class Between : Above()
class Contextual : Between(), Inside
class ContextualBoth : Both(), Inside, Named

fun show(value: Any) {
    (value as Stated).state += "!"
    println((value as Named).name + " " + value.state + " " + (value as Called).call())
}

fun main() {
    show(Own())
    show(Library())
    println((OwnBoth() as Named).name + (LibraryOfBoth() as Named).name + (ContextualBoth() as Named).name)
    with("c") { println((Contextual() as Inside).name + (ContextualBoth() as Inside).name) }
}
