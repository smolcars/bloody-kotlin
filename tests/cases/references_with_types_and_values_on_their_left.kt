fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
fun <T, R> each(xs: List<T>, f: (T) -> R): List<R> = xs.map(f)
fun <A, B, R> both(a: A, b: B, f: (A, B) -> R): R = f(a, b)
fun <R> make(f: () -> R): R = f()
fun <A, B, C> chain(f: (A) -> B, g: (B) -> C): (A) -> C = { g(f(it)) }
fun <T> List<T>.second(): T = this[1]
fun <T, R> List<T>.pick(i: Int, f: (T) -> R): R = f(this[i])
fun <T> T?.orElse(other: T): T = this ?: other
fun String?.size0(): Int = this?.length ?: 0
class Box<T>(val v: T, var w: T = v) {
    fun <R> with(r: R): Pair<T, R> = v to r
    fun get(): T = v
    fun over(x: Int): T = v
    fun over(x: String): List<T> = listOf(v)
    fun def(n: Int = 5): Pair<T, Int> = v to n
    override fun toString() = "Box($v)"
}
fun box(n: Int): Box<Int> { println("box $n"); return Box(n) }
fun two(xs: List<Int>, n: Int) = xs.map(box(n)::with)
open class Animal(val name: String) { open fun say(loud: Boolean = false) = if (loud) name.uppercase() else name }
class Dog : Animal("dog") { fun twice(x: Animal) = name + x.name }
fun main() {
    println(conv(listOf(1, 2), List<Int>::second)); println(make(listOf(3, 4)::second)); println(each(listOf(listOf("a", "b")), List<String>::second))
    println(conv(Box(1), Box<Int>::v)); println(conv(Box("a"), Box<String>::get)); println(both(Box(1), 2, Box<Int>::over)); println(both(Box(1), "2", Box<Int>::over))
    println(both(Box(1), "r", Box<Int>::with)); println(conv(Box(2), Box<Int>::def)); println(both(Box(2), 3, Box<Int>::def))
    println(make(box(1)::v)); println(make(box(2)::get)); println(conv(1, box(3)::over)); println(conv("s", box(4)::over)); println(conv("s", box(5)::with)); println(make(box(6)::def)); println(two(listOf(1, 2), 7))
    val s: String? = if (System.nanoTime() > 0) null else "a"
    println(conv(s, String?::size0)); println(make(s::size0)); println(conv("else", s::orElse)); println(conv(s, String?::orEmpty))
    println(chain(Box<Int>::get, box(8)::with)(Box(9)))
    println(make(Dog()::say)); println(conv(true, Dog()::say)); println(conv(Dog(), Dog::say)); println(conv(Dog(), Animal::say)); println(both(Dog(), Dog(), Dog::twice)); println(each(listOf(Dog()), Dog()::twice))
    println(conv(1, listOf("x", "y")::get)); println(each(listOf(0, 1), arrayOf("p", "q").toList()::get)); println(conv("b", listOf("a", "b")::indexOf)); println(conv(mapOf(1 to "one"), Map<Int, String>::size))
    println(conv("k", mapOf("k" to 2)::get)); println(conv(2, setOf(1, 2)::contains)); println(make((1..3)::toList)); println(conv(3, (1..3)::contains)); println(make("${1}x"::length))
    val sink = mutableListOf<Any>(); listOf(1, 2).forEach(sink::add); println(sink); val nums: List<Pair<Int, String>> = listOf("a").map(box(1)::with); println(nums)
    println(listOf(Box(3), Box(1)).sortedBy(Box<Int>::v)); println(listOf(Box(3), Box(1)).maxOf(Box<Int>::get)); println(listOf(Box(1)).map(Box<Int>::w)); if (s == null) println(conv(1, "abc".takeIf { it.length > 2 }!!::get))
    val any: Any = "text"; if (any is String) { println(make(any::length)); println(conv(1, any::drop)) }
    println(listOf(1, 2).pick(1, listOf(5, 6, 7)::get)); println(listOf("a", "b").pick(0, StringBuilder("z")::append)); println(with(Box(4)) { conv("w", this::with) })
}
