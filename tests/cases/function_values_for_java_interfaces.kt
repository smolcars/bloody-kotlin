// Function values that are converted for a functional interface of the type arguments of a Java receiver
// CASE: of the same types, of supertypes and of results that are subtypes
import java.util.Optional
fun <T> each(o: Optional<T>, f: (T) -> Unit) { o.ifPresent(f) }
fun <T : Any> all(o: Optional<out T>, f: (T) -> Unit) { o.ifPresent(f) }
fun star(o: Optional<*>, f: (Any?) -> Unit) { o.ifPresent(f) }
class Show : (Any) -> Unit { override fun invoke(x: Any) { println("show $x") } }
fun main() {
    val f: (Int) -> Unit = { println(it) }; val any: (Any?) -> Unit = { println("any $it") }; val nullable: (Int?) -> Unit = { println("n $it") }
    Optional.of(1).ifPresent(f); Optional.of(1).ifPresent(any); Optional.of(1).ifPresent(nullable); Optional.of(1).ifPresent(Show())
    each(Optional.of(2), f); all(Optional.of(3), f); star(Optional.of(4), any)
    val even: (Int) -> Boolean = { it % 2 == 0 }; val text: (Any) -> String = { "<$it>" }; val fail: (Any) -> Nothing = { error("x") }
    println(listOf(1, 2).stream().filter(even).map(text).toList()); val xs = mutableListOf(1, 2); xs.removeIf(even); println(xs)
    println(Optional.of(1).map(text).get()); println(runCatching { Optional.of(1).map<String>(fail) }.isFailure)
    val order: (Any, Any) -> Int = { a, b -> b.hashCode() - a.hashCode() }; val ys = mutableListOf(1, 3, 2); ys.sortWith(order); java.util.Collections.sort(ys, order); println(ys)
    val merge: (Int, Int) -> Int? = { a, b -> a + b }; val m = hashMapOf("a" to 1); m.merge("a", 2, merge); println(m); m.computeIfAbsent("b") { 5 }; val c: (String) -> Int = { it.length }; m.computeIfAbsent("cc", c); println(m.toSortedMap())
}
