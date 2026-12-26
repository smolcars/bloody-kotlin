// The common supertype of generic types nests as deep as they do, but for a type
// that is its own argument, as an enum's.
import kotlin.reflect.*

open class Cmd; class P1 : Cmd(); class P2 : Cmd()
class Box<T>(val v: T)
class M<K, V>
abstract class Self<T : Self<T>>; class S1 : Self<S1>(); class S2 : Self<S2>()
enum class E { X }
enum class F { Y }
inline fun <reified T> ty(vararg x: T) = typeOf<T>().toString().substringBefore(" (")

fun first(): Cmd { val m = listOf("a" to Box(P1()), "b" to Box(P2())).toMap(); return m["a"]!!.v }

fun main() {
    println(first()::class.java.name)
    println(ty("a" to Box(P1()), "b" to Box(P2())))
    println(ty(Box(Box(Box(P1()))), Box(Box(Box(P2())))))
    println(ty(listOf(Box(P1())), setOf(Box(P2()))))
    println(ty(M<P1, Box<P1>>(), M<P2, Box<P2>>()))
    println(ty(Box(S1()), Box(S2())))
    println(ty(listOf(E.X), listOf(F.Y)))
    println(ty({ Box(P1()) }, { Box(P2()) }))
}
