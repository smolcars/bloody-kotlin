open class Animal { open fun name() = "animal" }
class Dog : Animal() { override fun name() = "dog" }
class Cell<T : Animal>(var v: T)
class Sink<in T> { val got = ArrayList<Any?>(); fun put(x: @UnsafeVariance T) { got.add(x) } }
fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
fun <T : Animal> read(c: Cell<T>, f: (T) -> String): String = f(c.v)
fun <T> first(l: List<T>, f: (T) -> Unit): T { f(l[0]); return l[0] }
fun <K, V> addTo(m: MutableMap<in K, in V>, k: K, f: () -> V) { m[k] = f() }
fun <T> put(s: Sink<T>, x: T) { s.put(x) }
fun <T> fill(l: MutableList<in T>, f: () -> T) { l.add(f()) }
fun <T, M : MutableMap<in String, in Int>> List<T>.count(m: M, key: (T) -> String): M { for (e in this) m += key(e) to 1; return m }
fun <T, C : MutableCollection<in T>> List<T>.copy(to: C): C { for (e in this) to += e; return to }
fun <E : Enum<E>> named(e: E): String = e.name
fun <T : Comparable<T>> larger(a: T, b: T, f: (T) -> Unit): T { val m = if (a > b) a else b; f(m); return m }
enum class Color { RED, BLUE }
fun main() {
    val out: Cell<out Animal> = Cell(Dog())
    println(read(out) { it.name() })
    println(read(out as Cell<*>) { it.name() })
    val star: List<*> = listOf("a", 1)
    println(first(star) { println(it) })
    val nums: List<out Number> = listOf(1, 2.5)
    println(first(nums) { println(it.toInt()) }.toInt())
    val m: MutableMap<Any, Any> = LinkedHashMap()
    addTo(m, "k") { 1 }
    addTo(m as MutableMap<in String, in Number>, "l") { 2.5 }
    println(m)
    val sink = Sink<Any>()
    put(sink, "x"); put(sink as Sink<String>, "y")
    println(sink.got)
    val l: MutableList<in Int> = mutableListOf<Any>("z")
    fill(l) { 3 }
    fill<Number>(mutableListOf<Any?>()) { 4 }
    l += 5
    println(l)
    println(listOf("a", "b").count(HashMap<Any?, Any>()) { it })
    println(listOf("a", "b").copy(ArrayList<CharSequence>()))
    println(named(Color.RED) + larger(Color.RED, Color.BLUE) { println(it) })
    same({ x: List<*> -> println(x) }, { star })
    same({ x: MutableList<in Int> -> x.add(6) }, { l })
    same({ x: MutableList<in Int> -> x.add(7) }, { mutableListOf<Any>(1) })
    same({ x: Cell<out Animal> -> println(x.v.name()) }, { Cell(Dog()) })
    same({ x: Cell<*> -> println(x.v.name()) }, { out })
    same({ x: Class<*> -> println(x.simpleName) }, { "a".javaClass })
    same({ x: Comparable<String> -> println(x.compareTo("b")) }, { "a" })
    same({ x: Comparable<*> -> println(x) }, { 1 })
    same({ x: Any -> println(x) }, { l[0]!! })
    println(l)
}
