import java.util.*
import java.util.stream.*
import kotlin.reflect.*

open class Base<T>(val id: T, var next: T?, val all: List<T>) {
    fun give(): T = id
    fun take(x: T) = println("took $x")
    val self: Base<T> get() = this
}
class User : Base<Long>(1L, 2L, listOf(3L))
interface Keyed<K> { val key: K; fun ask(): K = key }
class Direct : Keyed<String> { override val key = "direct" }
abstract class Between : Keyed<String>
class Far : Between() { override val key get() = "far" }
open class Middle<A, B>(val first: A, val second: B) : Base<B>(second, null, listOf())
class Low : Middle<Int, String>(1, "low")
class Counts : LinkedHashMap<String, Long>()
class Item(val i: Int, val s: String)
enum class Color { Red, Blue }

fun <A, B> on(a: A, f: (A) -> B): B = f(a)
fun <A, B> with2(a: A, b: B, f: (A, B) -> Unit) = f(a, b)
fun <R, T> set(r: R, p: KMutableProperty1<R, T>, v: T) = p.set(r, v)
fun <T> id(x: T): T = x
fun length(x: String): Int = x.length

fun main() {
    val users = listOf(User(), User())
    val ids: List<Long> = users.map(User::id)
    println(ids.sum() + users.map(User::give).sum())
    println(users.associateBy(User::id).keys)
    println(users.sortedBy(User::id).size + users.sortedWith(Comparator.comparing(User::id)).size)
    println(users.stream().collect(Collectors.toMap(User::id, User::give) { a, _ -> a }))
    println(users.flatMap(User::all).first() + 1L)
    val user = User()
    set(user, User::next, 5L)
    println(on(user, User::next)!! + 1L)
    with2(user, 7L, User::take)
    println(on(user, User::self).id + id(User::id).get(user))
    println(on(Direct(), Direct::key).length + on(Far(), Between::ask).length)
    println(listOf<Between>(Far()).map(Between::key).map(::length))
    println(on(Low(), Low::first) + 1)
    println(on(Low(), Low::second).length + on(Low(), Low::id).length)
    println(on(Counts().apply { put("a", 1L) }) { it["a"] })
    println(on(Pair("x", 2), Pair<String, Int>::second) + 1)
    val items: List<Item?> = listOf(Item(2, "b"), Item(1, "a"))
    println(items.sortedWith(Comparator.comparing(Item::i)).map { it!!.s })
    println(items.sortedWith(Comparator.comparingInt(Item::i)).size + items.maxWithOrNull(Comparator.comparing(Item::s))!!.i)
    println(items.stream().sorted(Comparator.comparing(Item::s)).count())
    println(listOf<String?>("bb", "a").sortedWith(Comparator.comparing(::length)))
    println(listOf<Color>(Color.Blue, Color.Red).sortedWith(Comparator.comparing(Color::name)))
    println(Collections.max(listOf(Color.Blue, Color.Red)))
    println(EnumSet.copyOf(listOf(Color.Blue)).stream().sorted(Comparator.comparing<Color, Color> { it }.reversed()).count())
}
