// LIBRARY: friend
// A test overrides the internal members of its main module, with their visibility or a wider one.
// An internal setter implements an interface's.
// FILE: lib/Library.kt
package lib

open class Base {
    internal open fun call(): String = "call"
    internal open val name: String get() = "name"
    var state: String = "state"
        internal set
    fun all() = call() + " " + name + " " + state
}

open class Open { protected open fun call(): String = "open"; protected open val name: String = "name" }
// FILE: Main.kt
import lib.*

interface Named { val name: String; fun call(): String }
interface Stated { var state: String }

class Same : Base(), Stated {
    internal override fun call() = "same " + super.call()
    internal override val name get() = "same " + super.name
}
class Inherited : Base() {
    override fun call() = "inherited " + super.call()
    override val name get() = "inherited " + super.name
}
class Public : Base(), Named {
    public override fun call() = "public " + super.call()
    public override val name get() = "public " + super.name
}
class Implementation : Named { override fun call() = "delegate"; override val name = "delegated" }
class Delegating(named: Named) : Open(), Named by named { fun both() = super<Open>.call() + super<Open>.name }

fun main() {
    val same = Same()
    (same as Stated).state = "set"
    println(same.all() + same.call())
    println(Inherited().all() + Inherited().name)
    val named: Named = Public()
    println(Public().all() + named.call() + named.name)
    val delegating = Delegating(Implementation())
    println((delegating as Named).call() + delegating.name + delegating.both())
}
