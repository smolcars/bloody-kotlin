import java.util.function.Function
import java.util.function.Supplier
import java.util.stream.Collectors
import kotlin.reflect.*
fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
fun <T, R> each(xs: List<T>, f: (T) -> R): List<R> = xs.map(f)
fun <A, B, R> both(a: A, b: B, f: (A, B) -> R): R = f(a, b)
fun <R> make(f: () -> R): R = f()
fun <T> pick(a: T, b: T, isFirst: Boolean): T = if (isFirst) a else b
fun <T, R> nameOf(f: KFunction1<T, R>): String = f.name
fun <T, V> read(x: T, p: KProperty1<T, V>): V = p.get(x)
fun <R> supply(s: Supplier<R>): R = s.get()
fun <T, R> applied(x: T, f: Function<T, R>): R = f.apply(x)
fun <T> done(x: T, f: (T) -> Unit): T { f(x); return x }
fun interface Maker<T> { fun make(n: Int): T }
fun <T> made(m: Maker<T>): T = m.make(3)

open class Shape { open fun area() = 1.0; override fun toString() = "Shape" }
class Square(val side: Double = 2.0) : Shape() { override fun area() = side * side; override fun toString() = "Square($side)" }
class Pack<T>(val item: T, var count: Int = 1) {
    fun swap(other: T): Pack<T> = Pack(other, count)
    fun <R> to2(f: (T) -> R): R = f(item)
    fun same(p: Pack<T>): Boolean = p.item == item
    override fun toString() = "Pack($item, $count)"
    companion object { fun <E> empty(e: E): Pack<List<E>> = Pack(emptyList()) }
}
object Tools { fun twice(n: Int) = n * 2; fun <T> list(x: T) = listOf(x); val name = "tools" }
enum class Level { LOW, HIGH; fun up(n: Int = 1) = ordinal + n }
fun <T> Pack<T>.open(): T = item
fun <T> T.tagged(tag: String = "t"): String = "$tag:$this"
fun Int.times2(): Int = this * 2
fun over(x: Int): String = "int$x"
fun over(x: String): Int = x.length
fun over(x: Int, y: Int): Int = x + y
fun <T : Any> notNull(x: T?): T = x!!
fun log(x: Any?, level: Int = 0): Int { println("log $x $level"); return level }
fun <T : Comparable<T>> top(xs: List<T>): T = xs.max()
fun <T> idOf(x: T): T = x
val Shape.label: String get() = "label"
val <T> List<T>.last2: T get() = this[size - 1]
val top = "top"

fun main() {
    println(conv(Pack("a"), Pack<String>::item)); println(read(Pack(1), Pack<Int>::count)); println(both(Pack(1), 2, Pack<Int>::swap)); println(conv(2, Pack(1)::swap))
    println(conv(Pack(5), Pack<Int>::open)); println(make(Pack(6)::open)); println(conv(1, Tools::twice)); println(conv("l", Tools::list)); println(make(Tools::name))
    println(conv(1, Pack.Companion::empty))
    println(both(1, 2, ::over)); println(conv("abc", ::over)); println(both(Level.HIGH, 3, Level::up)); println(conv(Level.LOW, Level::up)); println(Level.values().map(Level::name))
    println(listOf("1", "2").map(String::toInt)); println(listOf("1", "2").map(Integer::parseInt)); println(listOf(1, 2).map(Int::toString)); println(listOf(1, 2).map(Int::times2))
    println(listOf("b", "a").stream().map(String::length).collect(Collectors.toList())); println(listOf("b", "a").stream().map(String::uppercase).toList()); println(listOf(1, 2).stream().map(::over).toList())
    println(supply(::Square)); println(supply { Square(1.0) }.area()); println(applied(4.0, ::Square)); println(applied("x", ::Pack)); println(applied(listOf(3, 1), ::top)); println(made(::Pack)); println(made(::over)); println(made(Tools::list))
    println(nameOf(Int::times2)); println(nameOf<Int, Int>(::log2)); println(done(1, ::log)); println(done("z", ::println)); listOf(1).forEach(::log)
    println(listOf<Shape>(Square(), Shape()).map(Shape::area)); println(listOf(Square()).map(Shape::area)); println(listOf(Square()).map(Shape::label)); println(conv(listOf(1, 2), List<Int>::last2)); println(make(::top))
    println(pick(::over2, { it + 1 }, true)(1)); println(pick(::idInt, ::over2, false)(1)); println(conv(null as String?, ::idOf)); println(listOf(1, null).mapNotNull(::idOf)); println(conv(3 as Int?, ::notNull))
    println(listOf("a").map(::Pack).map(Pack<String>::item)); println(listOf("a" to 1).map(Pair<String, Int>::second)); println(mapOf(1 to "x").map(Map.Entry<Int, String>::value)); println(listOf(listOf(1), listOf(2, 3)).flatMap(::idOf)); println(listOf(3, 4).maxByOrNull(::negate))
    val f: Function<Int, Pack<Int>> = Function(::Pack); println(f.apply(9)); val g = sequence { yieldAll(listOf(1, 2).map(::idOf)) }; println(g.toList()); println(run(Tools::name)); println(1.let(::over)); println("q".let(::over)); println("q".run(String::length)); println(with(3, ::over)); println(listOf(1).associateWith(::over)); println(listOf(1, 2).groupBy(::over))
}
fun log2(x: Int): Int = x
fun over2(x: Int): Int = x * 10
fun idInt(x: Int): Int = x
fun negate(x: Int): Int = -x
