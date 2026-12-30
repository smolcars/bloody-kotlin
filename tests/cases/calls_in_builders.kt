// CASE: what a builder's lambda says of the type parameters
class Box<T> { val list = mutableListOf<T>(); fun put(x: T) { list.add(x) }; fun get(): T = list[0]; fun all(xs: Collection<T>) { list.addAll(xs) } }
fun <T> box(f: Box<T>.() -> Unit): Box<T> = Box<T>().apply(f)
fun <T> boxIt(f: (Box<T>) -> Unit): Box<T> = Box<T>().also(f)
fun <T, R> both(f: Box<T>.() -> Unit, g: (T) -> R): R { val b = Box<T>(); b.f(); return g(b.get()) }
fun <K, V> pairs(f: MutableMap<K, V>.() -> Unit): Map<K, V> = LinkedHashMap<K, V>().apply(f)
fun main() {
    val a = buildList { add(1); add(2) }
    println(a.sum())
    val b = buildList { add("a"); println(get(0).length); addAll(listOf("b", "c")) }
    println(b.joinToString { it.uppercase() })
    val c = buildMap { put("a", 1); put("b", 2); for ((k, v) in this) println(k.length + v) }
    println(c.values.sum())
    println(buildSet { add(1L); addAll(setOf(2L)) }.max() + 1)
    println(box { put("x"); println(get().length) }.get().length)
    println(boxIt { it.put(3); println(it.get() + 1) }.get() + 1)
    println(buildList { add(1); listOf(2, 3).forEach { add(it) } })
    println(buildList { listOf("a", "b").mapTo(this) { it.length } }.sum())
    println(buildList { addAll(listOf(1, 2).map { it.toString() }) }.first().length)
    println(buildList { val x = 5; run { add(x) }; apply { add(6) }; also { it.add(7) } }.sum())
    println(buildList { add(buildList { add(1) }) }[0][0] + 1)
    println(buildList { addAll(buildList { add("n") }) }[0].length)
    println(buildList { if (size == 0) add(1) else add(2) }[0] + 1)
    val w = both({ put(4) }) { it + 1 }; println(w)
    println(pairs { put(1, "z"); println(getValue(1).length); getOrPut(2) { "w" } }.values.joinToString("") { it })
    val d: List<Number> = buildList { add(1); add(2.5) }
    println(d)
    val e = buildList<Int> { add(1) }
    println(e.sum() + buildList { add(e.first()); addAll(e) }.sum())
    val f = buildList { val q = listOf(3, 4); q.forEachIndexed { i, x -> add(i to x) } }
    println(f.map { (i, x) -> i + x })
    val g = sequence { yield(1); yieldAll(listOf(2, 3)) }
    println(g.sum())
    val h = iterator { yield("s"); for (i in 1..2) yield("t$i") }
    while (h.hasNext()) print(h.next().length)
    println()
    println(buildString { append(1); append(buildList { add('c') }.first()) })
    println(buildList { add(null); add(1) }.filterNotNull().sum())
    val m = buildMap { listOf("a" to 1).forEach { (k, v) -> put(k, v) }; putAll(mapOf("c" to 3)) }
    println(m.entries.sumOf { it.value })
}

// CASE: calls, members and declarations in a builder's lambda
import kotlin.experimental.ExperimentalTypeInference
class Box<T> { val list = mutableListOf<T>(); fun put(x: T) { list.add(x) }; fun get(): T = list[0]; val first: T get() = list[0] }
fun <T> box(f: Box<T>.() -> Unit): Box<T> = Box<T>().apply(f)
fun <T, R> boxTo(f: Box<T>.() -> R): R = Box<T>().run(f)
fun <T> two(f: Box<T>.() -> Unit, g: Box<T>.() -> Unit): Box<T> = Box<T>().apply(f).apply(g)
fun <T> named(name: String, n: Int = 0, f: MutableList<T>.() -> Unit): List<T> = mutableListOf<T>().apply(f)
interface Shape { val n: Int }
class Sq(override val n: Int) : Shape
class Ci(override val n: Int) : Shape { fun r() = n * 2 }
fun <T> pick(a: T, b: T): T = a
fun <T : Any> nn(x: T?): T = x!!
fun main() {
    println(buildList { for (i in 1..3) add(i * 2) }.sum())
    println(buildList { val x = readln2(); if (x.isEmpty()) add("e") else { add(x); add(x + x) } }.joinToString { it.uppercase() })
    println(buildList { add(Sq(1)); add(Ci(2)) }.sumOf { it.n })
    println(buildList<Shape> { add(Sq(1)); addAll(listOf(Ci(2))) }.sumOf { it.n })
    val s: Set<Shape> = buildSet { add(Sq(1)); add(Ci(4)) }; println(s.sumOf { it.n })
    println(buildList { when { size > 1 -> add(1); else -> add(2) } }[0] + 1)
    println(buildList { try { add(1) } finally { add(2) } }.size)
    println(buildList { add(1); while (size < 4) add(size) }.sum())
    println(buildMap { put("a", mutableListOf(1)); getValue("a").add(2); this["b"] = mutableListOf(3) }.values.flatten().sum())
    println(buildMap { for (c in "abca") this[c] = (this[c] ?: 0) + 1 }.toSortedMap())
    println(buildList { fun loc(i: Int) { add(i) }; loc(1); loc(2) }.sum())
    println(buildList { val f = { i: Int -> add(i) }; f(1); f(2) }.sum())
    println(buildList { listOf(1, 2, 3).filter { it > 1 }.forEach { x -> add("$x") } }.map { it.length })
    println(buildList { listOf(1, 2).map { it to "s$it" }.forEach { (a, b) -> add(b); add("$a") } }.joinToString("") { it.trim() })
    println(boxTo { put("r"); get().length } + 1)
    println(boxTo { put(1); get() } + 1)
    println(two({ put(1) }) { println(get() + 1) }.get() + 1)
    println(named("a") { add(1.5) }.sum()); println(named(name = "a", f = { add(2.5) }).sum())
    println(box { put(pick(1, 2)) }.get() + 1)
    println(box { put(nn<String>("q")) }.get().length)
    println(box { put(box { put(1) }) }.get().get() + 1)
    println(box { put(listOf(1, 2).map { it + 1 }) }.get().sum())
    println(box { put(1 to "a") }.get().second.length)
    println(box { put(mapOf("k" to listOf(1))) }.get().getValue("k").sum())
    println(box { put({ 5 }) }.get()() + 1)
    println(box { put { i: Int -> i + 1 } }.get()(1) + 1)
    println(box { put("s"); val l = first.length; println(l) }.first.length)
    println(buildList { add("b"); add("a"); sort() })
    println(buildList { add("b"); add("a"); sortBy { it.length }; println(first().length) })
    println(buildList { add(3); add(1); sortByDescending { it }; removeAll { it > 2 } })
    println(buildList { addAll(sequenceOf(1, 2)); addAll(arrayOf(3)); this += 4 }.sum())
    println(buildList { repeat(3) { add(it) } }.sum())
    println(buildList { listOf(1 to 'a').associateTo(HashMap()) { it }.forEach { (k, v) -> add("$k$v") } }[0].length)
    println(buildList { "a b".split(" ").mapIndexedTo(this) { i, x -> x + i } }.map { it.length })
    println(buildList { listOf("x").flatMapTo(this) { listOf(it, it) } }.map { it.length })
    println(sequence { var a = 0; while (a < 3) { yield(a); a++ } }.map { it + 1 }.toList())
    println(sequence { yield(1); yieldAll(sequence { yield(2) }) }.sum())
    println(sequence { val x = 1; yield(x to "z") }.first().second.length)
    println(buildList { add(1); return@buildList }.sum())
    println(buildList { add(null); add("s") }.map { it?.length })
    println(buildList { add(if (size > 0) "a" else null) }.map { it?.length })
    println(listOf(1, 2).let { l -> buildList { addAll(l); add(l.size) } }.sum())
    println(buildList { val o = object { fun f() = add(7) }; o.f() }.sum())
    val r = runCatching { buildList { add(1); error("x") } }; println(r.isFailure)
    println(buildList { add(1L); add(maxOf(1L, 2L)) }.sum())
    println(buildList { add(1); add(2) }.let { it.sum() })
    val lz by lazy { buildList { add("lz") } }; println(lz[0].length)
    println(buildList { addAll(emptyList()); add(3) }.sum())
    println(buildList { add(emptyList()); add(listOf(3)) }.flatten().sum())
    println(buildMap { putAll(listOf("a" to 1)); putIfAbsent("b", 2); keys.forEach { println(it.length) } }.values.sum())
    println(buildMap { compute("a") { k, v -> (v ?: 0) + k.length }; merge("a", 5) { a, b -> a + b } }["a"]!! + 1)
}
fun readln2() = "in"

// CASE: branches in a builder's lambda
class Bag<T> {
    val all = mutableListOf<T>()
    fun put(v: T) { all.add(v) }
    fun make(f: () -> T) { all.add(f()) }
    fun makeAll(f: () -> List<T>) { all.addAll(f()) }
    fun change(f: (T) -> T) { val n = all.map(f); all.clear(); all.addAll(n) }
    fun get(): T = all.last()
}
val <E> Bag<E>.newest: E get() = all.last()
val <E> Bag<E>.oldest: E? get() = all.firstOrNull()
fun <T> bag(f: Bag<T>.() -> Unit): Bag<T> = Bag<T>().apply(f)
fun <T, R> Bag<T>.fold1(start: R, f: (R, T) -> R): R { var r = start; for (x in all) r = f(r, x); return r }
fun takeText(s: String) = println("text $s")
fun takeLong(s: Long) = println("long $s")
fun text(): String? = null
fun some(b: Boolean): String? = if (b) "some" else null
fun main() {
    println(bag { put("a"); val x = some(false) ?: run { put("r"); "run" }; put(x) }.all)
    println(bag { text() ?: run { put(1); put(2) }; put(3) }.all)
    println(buildList { var r: MutableList<Int>? = null; for (i in 0..2) { r?.add(i) ?: run { r = mutableListOf(i) } }; add("a"); add(r.toString()) })
    println(bag { make { 1 }; make { 2 } }.all.sum())
    println(bag { makeAll { listOf("a", "b") }; make { "c" } }.all.joinToString { it.uppercase() })
    println(bag { put(1); change { it + 1 }; change { x -> x * 3 } }.all)
    println(bag { put("q"); takeText(newest); println(oldest?.length) }.all)
    println(bag { put(2); println(fold1(1) { a, b -> a + b }); println(fold1("") { a, b -> a + b }) }.all)
    println(bag { put("q"); val l = if (all.size > 1) { put("n"); newest } else run { put("m"); "k" }; put(l) }.all)
    println(buildList { add("x"); println(if (size > 3) first().length else run { add("y"); size }) })
    println(buildList { add("x"); println(1 + sumOf { it.length }); println(maxOf { it.length } + 1) })
    println(buildList { add("x"); addAll(flatMap { listOf(it, it) }) })
    println(buildList { add(2); add(map { it + 1 }.first()); add(first { it > 2 }) })
    println(buildMap { put("a", 1); println(map { (k, v) -> k.length + v }); val z = get("b") ?: run { put("b", 5); 6 }; put("c", z) })
    println(buildList { add('c'); add(getOrNull(4) ?: 'd'); add(getOrElse(5) { 'e' }) })
    println(buildList { add("a"); add(if (size > 0) get(0) else "z"); addAll(if (size > 9) listOf("q") else emptyList()) })
    println(buildList { val b = listOf(1).map { bag { put(it) } }; addAll(b.map { it.get() }) })
    println(buildList { try { add("t") } catch (e: Exception) { add("c") } finally { add(some(true) ?: run { "f" }) } })
    println(buildList { add(when (size) { 0 -> "zero"; 1 -> run { "one" }; else -> some(true)!! }) })
    println(sequence { val s = some(false) ?: run { "out" }; yield(s); if (s.length > 2) yield("in") }.toList())
    println(bag { put(3L); val v = if (all.size > 3) get() else null; put(v ?: 7) ; takeLong(get()) }.all.map { it + 1L })
    println(bag { put(5L); val v = when { all.size > 3 -> get(); all.isEmpty() -> null; else -> newest }; if (v != null) put(v) }.all.map { it + 1L })
    println(buildList { add(listOf(1)); add(run { listOf(2) }); add(some(false)?.let { listOf(it.length) } ?: emptyList()) }.flatten().sum())
    val lz by lazy { buildList { for (i in lastIndex downTo -1) add("lz") } }; println(lz[0].length)
}

// CASE: lambdas that return a builder's values
class Bld<T> { val fs = ArrayList<() -> T>(); fun foo(fn: () -> T) { fs.add(fn) }; fun put(x: T) { fs.add { x } } }
fun <T> build(fn: Bld<T>.() -> Unit): List<T> = Bld<T>().also(fn).fs.map { it() }
fun some(b: Boolean): String? = if (b) "s" else null
fun num(b: Boolean): Int? = if (b) 7 else null
fun main() {
    println(build { foo { listOf(1, 2, 3).firstOrNull() } })
    println(build { foo { listOf(1, 2, 3).firstOrNull() ?: 0 } })
    println(build { foo { some(true) ?: "x" } })
    println(build { foo { some(true) } })
    println(build { foo { 1 } })
    println(build { foo { listOf(1).first() } })
    println(build { foo { if (fs.size > 3) 1 else 2 } })
    println(build { foo { listOf("a") } })
    println(build { foo { null }; foo { "a" } })
    println(build { foo { some(true)!! } })
    println(build { foo { num(false) ?: 0 } })
    println(build { foo { listOf("a").firstOrNull() ?: "b" } })
    println(build { foo { listOf(1).firstOrNull() ?: num(true)!! } })
    println(build { foo { if (fs.size > 3) num(true)!! else 2 } })
    println(build { foo { if (fs.size > 3) listOf(1).first() else 2 } })
    println(build { put(num(false) ?: 0) })
    println(build { put(listOf(1).firstOrNull() ?: 0) })
    println(build { put(if (fs.size > 3) listOf(1).first() else 2) })
    println(build { put(3L); put(if (fs.size > 3) 4 else 2) })
}
// CASE: calls at the end of a builder's lambda
// The call at the end of a builder's lambda waits for the builder, also as the receiver of an extension.
class Values<T> { val all = ArrayList<T>(); fun put(x: T) { all.add(x) } }
fun <T> Values<T>.newest(): T = all.last()
fun <T, R> T.use(f: (T) -> R): R = f(this)
fun <T, R> fill(f: (Values<T>) -> R): R = f(Values())
fun <T, R> fillHere(f: Values<T>.() -> R): R = Values<T>().f()
fun main() {
    println(fill { it.put("a"); it.newest() }.length)
    println(fillHere { put("ab"); newest() }.length)
    println(fill { v -> v.put("abc"); v.use { v.newest() } }.length)
    println(fill { v -> v.put(4); v.use { it.newest() } } + 1)
    val x: String = fill { v -> v.put("abcd"); v.use { it.put("abcde"); v.newest() } }
    println(x.length)
}
// CASE: branches of a lambda in a builder that takes no type of it
// The branches of a lambda in a builder that takes no variable of its own.
class Later<T> { val all = ArrayList<() -> T>(); fun add(f: () -> T) { all.add(f) }; fun put(x: T) { all.add { x } } }
fun <T> later(f: Later<T>.() -> Unit): List<T> = Later<T>().also(f).all.map { it() }
fun main() {
    println(later { add { if (all.size > 3) listOf("q").first() else 2 } })
    println(later { add { if (all.size > 0) listOf("q").first() else 2 }; add { when (all.size) { 9 -> 1.5; else -> listOf('c').last() } } })
    println(later { add { if (all.size > 3) "q" else 2 } })
    println(later { put(if (all.size > 3) listOf("q").first() else 2) })
    println(later { add { listOf<String>().firstOrNull() ?: 3 } })
    println(later { add { try { listOf("q").first() } catch (e: Exception) { 4 } } })
}
