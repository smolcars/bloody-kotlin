// CASE: literals beside other values of a builder
class Box<T>(var value: T) { fun put(v: T) { value = v } }
class Acc<T> { val all = mutableListOf<T>(); fun add(v: T) { all.add(v) }; fun last(): T? = all.lastOrNull(); fun addAll(v: Collection<T>) { all.addAll(v) } }
fun <T> acc(b: Acc<T>.() -> Unit): Acc<T> = Acc<T>().apply(b)
fun <T> accIt(b: (Acc<T>) -> Unit): Acc<T> = Acc<T>().also(b)
fun <T> pick(a: T, b: T): T = b
fun <T> show(what: String, l: Collection<T>) = println(what + " " + l.map { x -> val y: Any? = x; when (y) { is Int -> "I$y"; is Long -> "L$y"; is Short -> "S$y"; is Byte -> "B$y"; null -> "null"; else -> y.toString() } })
fun <T> kind(x: T) { val y: Any? = x; println(when (y) { is Int -> "Int $y"; is Long -> "Long $y"; is String -> "String $y"; null -> "null"; else -> "other $y" }) }
fun main() {
    show("a", buildList { addAll(listOf(2)); add(3) })
    show("d", buildList { add(3L); add(2) })
    show("e", acc { add(1); addAll(listOf(2)) }.all)
    show("f", accIt { it.add(1L); it.addAll(listOf(2)) }.all)
    val m = buildMap { put("a", 1L); put("b", (this["a"] ?: 0) + 1) }
    println(m)
    val n = buildMap { put("a", 1); for (k in listOf("a", "b")) put(k, (this[k] ?: 0) + 1) }
    println(n)
    val o: Map<String, Long> = buildMap { put("a", 1); val v = this["a"] ?: 0; put("b", v); kind(v) }
    println(o)
    show("g", acc { add("x"); val v = last() ?: "none"; add(v); kind(v) }.all)
    show("h", acc { add(5); val v = if (all.size > 3) last() else null; add(v ?: 7); kind(v) }.all)
    show("i", acc { add(5); val v = if (all.size > 3) last()!! else 8; add(v); kind(v) }.all)
    show("j", acc { add(5L); val v = when { all.size > 3 -> last()!!; all.isEmpty() -> null; else -> all.first() }; kind(v); if (v != null) add(v) }.all)
    show("k", acc { add(if (all.isEmpty()) 1 else 2); add(3) }.all)
    show("l", acc { add(if (all.isEmpty()) 1 else 2); add(3L) }.all)
    show("m", acc { add(pick(1, 2)); add(3L) }.all)
    show("n", acc { add(pick(1, last() ?: 4)); add(3) }.all)
    println(sequence { yieldAll(listOf(2, 3)); yield(4) }.toList())
    show("o", sequence { yieldAll(listOf(2, 3)); yield(4L) }.toList())
    println(buildMap { getOrPut(2) { "w" }; put(3, "x") })
    println(buildMap { putAll(mapOf("c" to 3)); put("d", 4) })
    show("p", buildSet { add(1); addAll(setOf(1, 2)); remove(1) })
    show("q", buildList { addAll(emptyList()); add(1) })
    show("r", buildList { add(try { "1".toInt() } catch (e: Exception) { 0 }); add(try { 5 } catch (e: Exception) { 0 }) })
    show("s", buildList { add(1); val x = firstOrNull() ?: return@buildList; add(x) })
    show("t", buildList { val b = Box(1); add(b.value); b.put(first()); add(b.value + 1) })
    show("u", buildList { add(null); add(2); val x = last() ?: 9; add(x) })
    show("v", buildList<Long> { add(1); addAll(listOf(2)); add(firstOrNull() ?: 0) })
    show("w", buildList { add("a"); add(if (size > 0) get(0) else "z"); addAll(if (size > 9) listOf("q") else emptyList()) })
    show("x", buildList { add(1u); addAll(listOf(2u)); add(firstOrNull() ?: 0u) })
    show("y", buildList { add('c'); add(getOrNull(4) ?: 'd'); add(getOrElse(5) { 'e' }) })
}

// CASE: literals beside a Long in a builder
class Acc<T> { val all = mutableListOf<T>(); fun add(v: T) { all.add(v) }; fun last(): T? = all.lastOrNull(); fun addAll(v: Collection<T>) { all.addAll(v) } }
fun <T> acc(b: Acc<T>.() -> Unit): Acc<T> = Acc<T>().apply(b)
fun <T> show(what: String, l: Collection<T>) = println(what + " " + l.map { x -> val y: Any? = x; when (y) { is Int -> "I$y"; is Long -> "L$y"; is Short -> "S$y"; is Byte -> "B$y"; null -> "null"; else -> y.toString() } })
fun main() {
    show("1", acc { add(3L); add(2) }.all)
    show("2", acc { add(2); add(3L) }.all)
    show("3", acc { add(3L); addAll(listOf(2)) }.all)
    show("4", acc { all.add(3L); all.add(2) }.all)
    show("5", buildSet { add(3L); add(2) })
    show("7", buildList { addAll(listOf(2, 3L)) })
    show("8", buildMap { put(1, 2L); put(3L, 4) }.values)
    show("9", buildMap { put(1, 2L); put(3L, 4) }.keys)
    show("10", buildList { add(3L); add(0, 2); set(0, 2) })
    show("11", buildList { add(3L); add(-2) ; add(2 + 1); add(('a').code)})
    show("12", buildList { add(3L); this += 4; plusAssign(5) })
    show("13", buildList { add(3L); addAll(arrayOf(4)) })
}
