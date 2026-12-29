// CASE: another value
// REJECT: was expected
sealed class Over<T : Any>(val default: T) {
    abstract fun String.value(): T
    fun T.shown() = "<$this>"
}
fun ask(o: Over<*>, p: Over<*>, c: String) { with(o) { println(p.default.shown()) } }
fun main() { }
// CASE: another type
// REJECT: was expected
sealed class Over<T : Any>(val default: T) {
    abstract fun String.value(): T
    fun T.shown() = "<$this>"
}
fun ask(o: Over<*>, c: String) { with(o) { println("a".shown()) } }
fun main() { }
// CASE: a list of another value
// REJECT: was expected
class Shower<T>(val show: (T) -> String)
class Saved<T>(val shower: Shower<T>, val value: T, val values: List<T>)
fun <T> all(s: Shower<T>, v: List<T>) = v.joinToString { s.show(it) }
fun star(v: Saved<*>, w: Saved<*>) = all(v.shower, w.values)
fun main() {}
