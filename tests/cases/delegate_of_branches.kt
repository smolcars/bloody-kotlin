import kotlin.reflect.KProperty
import kotlin.reflect.typeOf

class Ref<D>(val value: D)
open class Source<out T>(val value: T)
class First<out T>(value: T) : Source<T>(value)
class Second<out T>(value: T) : Source<T>(value)

operator fun <V> Ref<V>.getValue(owner: Any?, property: KProperty<*>): V = value
operator fun <V> Source<V>.getValue(owner: Any?, property: KProperty<*>): V = value

@Suppress("UNCHECKED_CAST")
fun <E> List<Ref<*>>.element(i: Int): Ref<E> = this[i] as Ref<E>
fun <T> same(x: T): T = x
fun <T> made(f: () -> T): T = f()
inline fun <reified T> show(x: T) = println("${typeOf<T>().toString().substringBefore(" (")} $x")

// Each branch is a call that only the property's type, through getValue, tells
// the type argument of.
fun main(args: Array<String>) {
    val refs = listOf(Ref("x"), Ref("y"), Ref(3))
    val some = args.isEmpty()
    val either: String by if (some) refs.element(0) else refs.element(1)
    show(either)
    val nested: String by if (some) (if (refs.size > 5) refs.element(0) else refs.element(1)) else refs.element(0)
    show(nested)
    val chosen: Int by when {
        refs.size > 5 -> refs.element(0)
        some -> refs.element(2)
        else -> refs.element(1)
    }
    show(chosen)
    val passed: String by same(refs.element(0))
    show(passed)
    val returned: String by made { refs.element(1) }
    show(returned)
    val last: String by run { if (some) refs.element(0) else refs.element(1) }
    show(last)
    val lists: List<String> by if (some) First(listOf()) else Second(emptyList())
    show(lists)
}
