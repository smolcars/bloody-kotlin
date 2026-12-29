fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
abstract class Animal
interface Loud
class Dog : Animal(), Loud
class Cat : Animal(), Loud
open class Stone
fun ok(c: Boolean) {
    same({ x: Animal -> println(x is Loud) }, { if (c) Dog() else Cat() })
    same({ x: Loud -> println(x is Animal) }, { if (c) Dog() else Cat() })
    same({ x: List<Animal> -> println(x.size) }, { listOf(Dog(), Cat()) })
    same({ x: List<Comparable<*>> -> println(x) }, { listOf(1, "a") })
    same({ x: List<java.io.Serializable> -> println(x) }, { listOf(1, "a") })
    same({ x: List<Number> -> println(x) }, { listOf(1, 2.0, 3L) })
}
fun main() { ok(true); ok(false) }
