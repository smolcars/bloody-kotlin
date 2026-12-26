// The type of a property reaches the last call of its delegate's lambda.
import kotlin.properties.ReadOnlyProperty

interface Key
sealed interface Route : Key { data object Home : Route; data object Chat : Route }
class Stack<T : Key>(val l: List<T>) { override fun toString() = l.toString() }
fun <T : Key> stack(vararg t: T): Stack<T> = Stack(t.toList())
class Serializer<T>
fun <T : Key> serializer(): Serializer<Stack<T>> = Serializer()
fun <T> property(v: T): ReadOnlyProperty<Any?, T> = ReadOnlyProperty { _, _ -> v }
fun <T : Any> saved(s: Serializer<T>, init: () -> T): ReadOnlyProperty<Any?, T> = property(init())
fun <T : Any> kept(init: () -> T): ReadOnlyProperty<Any?, T> = property(init())
fun <T : Any> made(s: Serializer<T>, init: () -> T): T = init()

val route: Route = Route.Chat
val a: Stack<Key> by saved(Serializer()) { stack(route) }
val b: Stack<Key> by saved(serializer()) { val r = route; Stack(listOf(r)) }
val c: MutableList<Key> by kept { mutableListOf(route) }
val d: Stack<Key> = made(Serializer()) { stack(route) }
val e by kept { stack(route) }

fun main() {
    c.add(Route.Home)
    val routes: Stack<Route> = e
    println(listOf(a, b, c, d, routes))
}
