fun <T> same(use: (T) -> Unit, give: () -> T) { use(give()) }
class Box<T>(var v: T)
open class Animal
class Dog : Animal() { override fun toString() = "dog" }
fun number() = 1
fun text() = "a"
fun none(): String? = null
fun box() = Box(1)
fun list() = listOf(1)
fun function(): () -> Int = { 1 }
fun dog() = Dog()
fun over() = "a"
fun over(n: Int = 1) = 1.5
fun nothing(): Nothing = throw IllegalStateException("no")
fun main() {
    same({ x: Any -> println(x) }, ::text)
    same({ x: Number -> println(x) }, ::number)
    same({ x: String? -> println(x) }, ::none)
    same({ x: Box<out Any?> -> println(x.v) }, ::box)
    same({ x: Box<in Int> -> x.v = 4; println(x.v) }, ::box)
    same({ x: Collection<Any?> -> println(x) }, ::list)
    same({ x: () -> Any -> println(x()) }, ::function)
    same({ x: Function<Any> -> println(x is Function0<*>) }, ::function)
    same({ x: Animal -> println(x) }, ::dog)
    same({ x: Comparable<Int> -> println(x.compareTo(2)) }, ::number)
    same({ x: CharSequence -> println(x) }, ::over)
    try { same({ x: Int -> println(x) }, ::nothing) } catch (e: IllegalStateException) { println(e.message) }
    same({ x -> println(x) }, ::box.let { { it().v } })
}
