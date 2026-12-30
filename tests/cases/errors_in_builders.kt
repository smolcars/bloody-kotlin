// CASE: wrong calls in builders
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY JETBRAINS: Main.kt:18:35: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:7:32: warning: RETURN_VALUE_NOT_USED_COERCION
// ONLY OURS: Main.kt:11:5: warning: RETURN_VALUE_NOT_USED
class Box<T> { val list = mutableListOf<T>(); fun put(x: T) { list.add(x) }; fun get(): T = list[0] }
fun <T> box(f: Box<T>.() -> Unit): Box<T> = Box<T>().apply(f)
fun a(s: String?, n: Int?) {
    val a: List<String> = buildList { add(s) }
    val b: List<String> = buildList { add(1) }
    buildList { add("a"); get(0).nothing() }
    buildList { add(n); get(0).inc() }
    buildList { add(n); get(0) + 1 }
    val c: Int = buildList { add("a") }[0]
    buildList { add("a") }[0].inc()
    buildList { }
    box { put(1); val x: String = get() }
    box { val x: String = get(); put(1) }
    val d = box { put(s) }.get().length
    val e: Box<String> = box { put(s) }
    val f: Box<Any> = box { put("a"); val y: Int = get() }
    buildList { add("a"); add(1) }.forEach { it.length }
    buildMap { put("a", 1) }["a"].inc()
    buildMap { put("a", 1); put(1, "a") }.keys.first().length
    val g: Map<String, Int> = buildMap { put("a", s) }
    buildList { addAll(listOf(s)) }[0].length
    buildList { listOf(n).forEach { add(it) } }.sum()
    buildList { val x = 1; x = 2; add(x) }
    val h: List<String> = buildList { addAll(buildList { add(1) }) }
    sequence { yield(s) }.first().length
    val i: Sequence<String> = sequence { yield(s); yield("a") }
    val j: List<String> = run { buildList { add(s) } }
    val k: List<List<String>> = buildList { add(buildList { add(s) }) }
}
// CASE: builders beside other values
// NAMES:
fun <T> pick(a: T, b: T): T = a
fun <E> last(f: MutableList<E>.() -> Unit): E = ArrayList<E>().apply(f).last()
fun a(c: Boolean, l: List<String>) { val r = if (c) l else buildList { add(1) } }
fun b(c: Boolean, l: List<String>) { val r = if (c) buildList { add(1) } else l }
fun c(l: List<String>) { val r = pick(l, buildList { add(1) }) }
fun d(l: List<String>) { val r = pick(buildList { add(1) }, l) }
fun e(l: List<String>?) { val r = l ?: buildList { add(1) } }
fun i(l: List<String>) { val r = listOf(l, buildList { add(1) }) }
fun k(l: List<String>) { val r = pick(buildList { add("a") }, buildList { add(1) }) }
fun m() { val r = pick(1, last { add("a") }) }
fun n() { val r = pick("a", last { add("a"); println(last().length) }) }
fun p(c: Boolean) { val r = if (c) "a" else last { add(1) } }
fun r() { val s: String = last { add("a"); println(last().length) }!! }
fun s() { val s: String = run { last { add("a"); println(last().length) } } }
fun main() {}
// CASE: sequences
// NAMES:
// OTHER ORDER: ours reports errors in the order in which it finds them, and kotlinc sorts them by place
fun some(b: Boolean): String? = if (b) "s" else null
fun main() {
    println(sequence { val s = some(false) ?: run { yield("in"); "out" }; yield(s) }.toList())
    println(sequence { val s = run { yield("in"); "out" }; yield(s) }.toList())
    println(sequence { yield("a"); val s = if (some(false) == null) run { yield("in"); "out" } else "q"; yield(s) }.toList())
    println(sequence { val s: String = some(false) ?: run { yield("in"); "out" }; yield(s) }.toList())
    println(sequence<String> { val s = some(false) ?: run { yield("in"); "out" }; yield(s) }.toList())
    println(sequence { for (i in 0..2) { some(false) ?: run { yield("i$i") } } }.toList())
    println(sequence { listOf(1, 2).forEach { yield(it); listOf("x").map { x -> yield(x.length) } } }.toList())
}
// CASE: errors in what a builder's lambda uses first
// NAMES:
// The type of a property or function is found while a builder's lambda is checked, and what is wrong there is reported.
fun lists() = buildList { add(Holder<Int>().missing); add(1) }
fun more() = buildList { println(Holder<Int>().wrong()); add(1) }
fun same() = buildList { add(Holder<Int>().fine); add("a") }
fun local() = buildList { add(object { val x = nothing1 }.x); add(1) }
class Holder<T> {
    val missing = nothing2<T>()
    fun wrong() = nothing3()
    val fine = 1
    val again = missing
}
