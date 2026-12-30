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
// CASE: errors in what a builder in a branch uses first
// NAMES:
// A builder is checked again if it is in a branch. The errors in a declaration whose type it needs stay.
fun h(s: String) = s.length
fun <T> id(x: T): T = x
class Bd<T> { fun yield(x: T) {} }
fun <T> mk(b: Bd<T>.() -> Unit): Bd<T> = Bd<T>().apply(b)
fun k1(c: Boolean) = if (c) buildList { add(m1()) } else emptyList()
fun m1() = h(1)
fun k2(c: Boolean?) = c ?: buildList { add(m2()) }
fun m2() = h(2)
fun k3(c: Boolean) = when { c -> buildList { add(m3()) }; else -> listOf(1) }
fun m3() = h(3)
fun k4(c: Boolean) = if (c) mk { yield(m4()) } else mk { yield(1) }
fun m4() = h(4)
fun k5(c: Boolean) = if (c) buildMap { put(1, p5) } else mapOf()
val p5 = h(5)
class A { fun k7(c: Boolean) = if (c) sequence { yield(m7()) } else emptySequence()
  fun m7() = h(7)
  val g8 get() = h(8)
  fun k8(c: Boolean) = if (c) sequence { yield(g8) } else emptySequence() }
fun k9(c: Boolean) { val o = object { fun a() = if (c) buildList { add(b()) } else listOf()
  fun b() = h(9) }; o.a() }
fun k10(c: Boolean) = if (c) buildList { val o = object { fun b() = h(10) }; add(o.b()) } else listOf()
fun k11(c: Boolean) = if (c) buildList { fun b() = h(11)
  add(b()) } else listOf()
fun k12(c: Boolean) = if (c) buildList { add(m12()) } else listOf()
fun m12() = if (true) buildList { add(m13()) } else listOf()
fun m13() = h(13)
fun k14(c: Boolean) = if (c) run { m14() } else id(1)
fun m14() = h(14)
fun k16(c: Boolean) = if (c) buildList { add(m16()) } else listOf()
fun m16() = buildList { val s: String = 5; add(s) }.first()
// CASE: lambdas that members take in a builder
// NAMES:
// ONLY OURS: Main.kt:22:62: RETURN_TYPE_MISMATCH
// OTHER ORDER: ours reports errors in the order in which it finds them, and kotlinc sorts them by place
// The lambda of a member without type parameters of its own gives what the builder has.
import java.util.concurrent.Callable
class Box<T>(var v: T) { fun upd(f: (T) -> T) { v = f(v) }; fun each(f: (T) -> Unit) = f(v); fun rec(f: T.() -> T) { v = v.f() } ; fun sup(f: Callable<T>) { v = f.call() }; fun lst(f: (List<T>) -> List<T>) { v = f(listOf(v)).last() } }
fun plain(f: () -> Int) = f()
fun long(f: () -> Long) = f()
fun str(a: Int = 1, f: (Int) -> String) = f(a)
fun b1(b: Box<Int>) = buildList { add("1"); b.upd { first() } }
fun b2(b: Box<Int>) = buildList { add("1"); b.sup { first() } }
fun b3(b: Box<Int>) = buildList { add(null); add(1); b.upd { first() } }
fun b4(b: Box<String>) = buildList { add(1); b.rec { first() } }
fun b5(b: Box<Int>) = buildList { add("a"); b.lst { this } }
fun b6() = buildList { add(1); plain { first(); "a" } }
fun b7() = buildList { add(1); long { first() } }
fun b8() = buildList { add(1); str { first() } }
fun b9(b: Box<Int>) = buildList { add("1"); b.upd { if (it > 1) first() else 1 } }
fun b10(b: Box<Int>) = buildList { add("1"); b.each { x -> val z: Int = first() } }
fun b11(b: Box<Int>) = buildList { add(1); b.upd { it.nope() } }
fun b12(b: Box<Int>) = buildList { add(1); b.upd { x, y -> x } }
fun b14(b: Box<in Int>) = buildList { add("1"); b.upd { first() } }
fun b15(b: Box<in Int>) = buildList { add(1); b.upd { first() } }
fun b16(b: Box<*>) = buildList { add(1); b.upd { first() } }
fun b17(b: Box<*>) = buildList { b.each { add(it) }; b.upd { first() } }
fun b18(b: Box<out Number>) = buildList { b.each { add(it) }; b.each { add(it.nope) } }
fun b19(b: Box<Int>) = buildList { add("1"); b.upd(fun(x: Int): Int { return first() }) }
fun b20(b: Box<Int>) = buildList { add("1"); b.upd { return@upd first() } }
fun b21(b: Box<Int>) = buildList { val s = 1; add(s); b.upd { s = 2; first() } }
