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
// CASE: arguments that only agree with each other
// REJECT: was expected
class Shower<T>(val show: (T) -> String)
class Saved<T>(val shower: Shower<T>, val value: T, val values: List<T>, val list: MutableList<T>, val nullable: List<T?>, val orNull: T?, val pair: Pair<T, String>, val same: Pair<T, T>)
fun <T> two(s: Shower<T>, a: List<T>, b: List<T>) = s.show(a.first())
fun <T> around(a: List<T>, s: Shower<T>, b: List<T>) = s.show(a.first())
fun <T> bare(s: Shower<T>, a: T, b: T) = s.show(a)
fun <T> first(a: T, b: List<T>, s: Shower<T>) = s.show(a)
fun <T> both(s: Shower<T>, p: Pair<T, T>) = s.show(p.second)
fun <T> present(s: Shower<T>, v: T & Any) = s.show(v)
fun <T> known(s: Shower<T>, m: MutableList<T>, l: List<T>) = s.show(m.first())
fun a(v: Saved<*>, w: Saved<*>) = two(v.shower, w.values, w.values)
fun b(v: Saved<*>, w: Saved<*>) = around(v.values, v.shower, w.values)
fun c(v: Saved<*>, w: Saved<*>) = around(w.values, v.shower, v.values)
fun d(v: Saved<*>, w: Saved<*>) = bare(v.shower, w.value, w.value)
fun e(v: Saved<*>, w: Saved<*>) = bare(v.shower, v.value, w.value)
fun f(v: Saved<*>, w: Saved<*>) = first(w.value, v.values, v.shower)
fun g(v: Saved<*>) = first(v.orNull, v.values, v.shower)
fun h(v: Saved<*>) = both(v.shower, v.pair)
fun i(v: Saved<*>, w: Saved<*>) = both(v.shower, w.same)
fun j(v: Saved<*>) = two(v.shower, v.values, v.nullable)
fun k(v: Saved<*>) = present(v.shower, v.value)
fun l(v: Saved<*>) = known(v.shower, mutableListOf(1), v.values)
fun m(v: Saved<*>) = bare<Nothing>(v.shower, v.value, v.value)
fun main() {}
