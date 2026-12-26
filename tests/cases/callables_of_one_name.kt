// An object without a fitting invoke operator, an interface or an enum
// class doesn't end the search for what a call of its name calls: the next
// scopes are searched. Nor does an imported property beside a class of its
// name. An explicitly imported class comes before the package's functions.
// FILE: Lib.kt
package lib
open class Views {
    class Hint(val n: Int, val s: String) : Views()
    override fun toString() = if (this is Hint) "view$n$s" else "view"
}
data class Alpha(val a: Int, val b: Int)
object Defaults {
    val Alpha: Alpha = Alpha(3, 4)
    val Call: (Any) -> String = { "call$it" }
}
class Call(val n: Int) { override fun toString() = "Call$n" }
class Item(val n: Int) { override fun toString() = "Item$n" }
class Mixed(val n: Int) { override fun toString() = "Mixed$n" }
fun Mixed(s: String) = "fun$s"
// FILE: lib/State.kt
package old
sealed interface State<T> {
    object Unset : State<Nothing> { override fun toString() = "unset" }
    interface Set { val n: Int }
    class Value<T>(val value: T) : State<T>
    companion object {
        @Suppress("UNCHECKED_CAST")
        fun <T> Unset(): State<T> = Unset as State<T>
        fun Set(x: Int): Set = object : Set { override val n = x }
    }
}
data class Tint(val a: Int)
object Tints { val Tint: Tint = Tint(8) }
open class Kinds { object Hint { override fun toString() = "kind" } }
// FILE: Main.kt
package app
import lib.Alpha
import lib.Call
import lib.Defaults.Alpha
import lib.Defaults.Call
import lib.Item
import lib.Mixed
import lib.Views.Hint
import old.Kinds
import old.State
import old.Tint
import old.Tints.Tint

fun Item(n: Int) = "pkg$n"
fun Item(s: String) = "pkg$s"
fun Mixed(n: Int) = "pkg$n"

class Adapter {
    interface Types
    data object Hint : Types
    fun make() = Hint(1, "a")
    fun mapped() = listOf(2 to "b").map { (n, s) -> Hint(n, s) }
    fun ref() = ::Hint
    fun obj(): Types = Hint
    fun isObj(a: Any) = a is Hint
}
class Inherits : Kinds() { fun both() = "${Hint(3, "c")} ${Hint}" }
class Iface { interface Hint; fun make() = Hint(4, "d") }
class Enum { enum class Hint { A }; fun make() = "${Hint(5, "e")} ${Hint.A}" }
class Invoked { object Hint { operator fun invoke(n: Int) = "inv$n" }; fun make() = "${Hint(6)} ${Hint(6, "f")}" }
class Beside {
    class Made(val n: Int) { override fun toString() = "Made$n" }
    object Called { operator fun invoke(n: Int) = "inv$n" }
    companion object {
        fun Made(n: Int) = "fun$n"
        fun Made(s: String) = "fun$s"
        fun Called(n: Int) = "fun$n"
    }
    fun all() = listOf(Made(1), Made("x"), Called(2), Beside.Made(3), Beside.Called(4))
}

fun main() {
    val a = Adapter()
    println("${a.make()} ${a.mapped()} ${a.ref()(7, "g")} ${a.obj()} ${a.isObj(a.obj())} ${a.isObj(a.make())}")
    println("${Inherits().both()} ${Iface().make()} ${Enum().make()} ${Invoked().make()}")
    println(Beside().all())
    val alpha = Alpha(a = Alpha.a + 1, b = Alpha.b)
    println("$alpha $Alpha ${Tint(Tint.a + 1)} $Tint ${Call(1)} ${Call("s")}")
    val unset: State<String> = State.Unset()
    println("$unset ${State.Unset} ${unset === State.Unset} ${State.Set(9).n}")
    println("${Item(1)} ${Item("s")} ${(::Item)(2)} ${Mixed(1)} ${Mixed("s")}")
}
