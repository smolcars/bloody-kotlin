// CASE: arguments of members that a scope function gives
class Chain(val name: String, var number: Int)
// Two reads of one value have the same captured types.
sealed class Over<T>(val default: T) {
    abstract fun Chain.value(): T
    abstract fun Chain.with(value: T): Chain
    fun isDefault(value: T) = value == default
    fun T.shown() = "<$this>"
    object Name : Over<String>("none") {
        override fun Chain.value() = name
        override fun Chain.with(value: String) = Chain(value, number)
    }
    object Number : Over<Int>(0) {
        override fun Chain.value() = number
        override fun Chain.with(value: Int) = Chain(name, value)
    }
}
class Cell<T>(var value: T) {
    fun read() = value
    fun write(t: T) { value = t }
}
fun ask(o: Over<*>, c: Chain) {
    with(o) { println(isDefault(c.value())) }
    with(o) { listOf(c).forEach { println(this.isDefault(it.value())) } }
    o.run { println("${c.with(c.value()).name} ${isDefault(default)}") }
}
fun Over<*>.own(c: Chain) = isDefault(c.value())
fun main() {
    for (o in listOf(Over.Name, Over.Number)) {
        ask(o, Chain("none", 1))
        println(o.own(Chain("x", 0)))
    }
    val cell: Cell<*> = Cell("cell")
    with(cell) { write(read()) }
    cell.run { write(value) }
    println(cell.value)
}
// CASE: receivers of extensions that are members
sealed class Over<T : Any>(val default: T) {
    abstract fun String.value(): T
    fun T.shown() = "<$this>"
    fun T.with(n: Int) = "<$this$n>"
    val T.twice get() = "$this$this"
    object Name : Over<String>("none") { override fun String.value() = this }
    object Text : Over<CharSequence>("x") { override fun String.value(): CharSequence = this + "!" }
}
fun ask(o: Over<*>, p: Over<out CharSequence>, c: String) { with(o) { println(c.value().shown()); println(default.shown()); println(c.value().with(1)); println(c.value().twice) }; with(p) { println(c.value().shown()) } }
fun main() { ask(Over.Name, Over.Text, "a") }
// CASE: lists of the captured type
class Shower<T>(val show: (T) -> String)
class Saved<T>(val shower: Shower<T>, val value: T, val values: List<T>, val byName: Map<String, T>)
fun <T> one(s: Shower<T>, v: T) = s.show(v)
fun <T> all(s: Shower<T>, v: List<T>) = v.joinToString { s.show(it) }
fun <T> named(s: Shower<T>, v: Map<String, T>) = v.entries.joinToString { it.key + s.show(it.value) }
fun star(v: Saved<*>) = one(v.shower, v.value) + all(v.shower, v.values) + named(v.shower, v.byName)
fun out(v: Saved<out Number>) = one(v.shower, v.value) + all(v.shower, v.values)
fun <Q> of(v: Saved<out Q>) = one(v.shower, v.value) + all(v.shower, v.values)
fun main() { val s = Saved(Shower<Int> { "<$it>" }, 1, listOf(2, 3), mapOf("a" to 4)); println(star(s)); println(out(s)); println(of(s)) }
// CASE: what is below an in projection
class Open<T>(var value: T)
fun <T> pick(x: Open<T>, all: List<T>): Int { all.forEach { x.value = it }; return all.size }
fun <T> last(all: List<T>, x: Open<T>): Int { x.value = all.last(); return all.size }
fun f(x: Open<in Number>, all: List<Number>, ints: List<Int>) = pick(x, all) + pick(x, ints) + last(all, x) + last(ints, x)
fun main() { val o = Open<Any>("a"); println(f(o, listOf(1, 2.5), listOf(3))); println(o.value) }
// CASE: several arguments of one value
class Shower<T>(val show: (T) -> String)
class Saved<T>(val shower: Shower<T>, val value: T, val values: List<T>, val definite: List<T & Any>, val same: Pair<T, T>)
fun <T> two(s: Shower<T>, a: List<T>, b: List<T>) = s.show(a.first()) + s.show(b.last())
fun <T> around(a: List<T>, s: Shower<T>, b: List<T>) = s.show(a.first()) + s.show(b.last())
fun <T> bare(s: Shower<T>, a: T, b: T) = s.show(a) + s.show(b)
fun <T> first(a: T, b: List<T>, s: Shower<T>) = s.show(a) + s.show(b.first())
fun <T> both(s: Shower<T>, p: Pair<T, T>) = s.show(p.second)
fun <T> compared(s: Shower<T>, v: T, c: Comparator<in T>) = s.show(v) + c.compare(v, v)
fun <T> each(s: Shower<T>, l: List<T>, f: (T) -> String) = s.show(l.first()) + f(l.first())
fun all(v: Saved<*>, c: Comparator<Any?>) {
    println(two(v.shower, v.values, v.values) + around(v.values, v.shower, v.values) + bare(v.shower, v.value, v.value) + first(v.value, v.values, v.shower))
    println(both(v.shower, v.same) + compared(v.shower, v.value, c) + two(v.shower, v.definite, v.values) + each(v.shower, v.values) { "$it" })
    println(two(b = v.values, a = v.definite, s = v.shower))
}
fun main() { all(Saved(Shower<Int> { "<$it>" }, 1, listOf(2, 3), listOf(4), 5 to 6), compareBy { it.hashCode() }) }
