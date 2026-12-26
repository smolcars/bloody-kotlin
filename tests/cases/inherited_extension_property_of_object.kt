// Extension properties that an object or a companion object inherits from a
// generic class or interface, imported or in scope, have its type arguments.
// FILE: Main.kt
import Named.tag
import Named.own
import Named.both
import Named.box
interface Tags<T> { val T.tag: String get() = "tag$this"; val T.both: String; val List<T>.box: T get() = first() }
open class Base<A, B> { val A.own: B? get() = null; val A.base: List<A> get() = listOf(this) }
object Named : Base<String, Int>(), Tags<String> { override val String.both get() = "both$this" }
class Outer { companion object : Base<Int, String>(), Tags<Int> { override val Int.both: String get() = "cboth$this" }
    fun f() = "${1.tag} ${1.both} ${1.own?.length} ${2.base[0].plus(1)} ${listOf(3).box.plus(1)}" }
class C2 : Base<Long, String>() { fun g() = 1L.base[0].plus(1L); val r = 5L.own?.length }
fun main() {
    println("a".tag.length); println("a".own?.plus(1)); println("a".both); println(listOf("q").box.length)
    println(Outer().f()); println(C2().g()); println(C2().r)
    with(Named) { println("b".tag); println("b".base[0].length) }
}
