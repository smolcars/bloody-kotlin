// CASE: values of other projections in a lambda
// NAMES:
// OTHER ORDER: ours reports errors in the order in which it finds them, and kotlinc sorts them by place
// ONLY OURS: Main.kt:24:26: ARGUMENT_TYPE_MISMATCH
class Box<T>(var v: T) {
    fun <R> nest(f: (Box<T>) -> R): R = f(this)
    fun <R> map(f: (T) -> R): R = f(v)
    fun from(o: Box<T>) { v = o.v }
    fun set(x: T) { v = x }
}
class Pr<T>(val a: Box<T>, val b: Box<T>)
fun <T> swap(a: Box<T>, b: Box<T>) { val t = a.v; a.v = b.v; b.v = t }
fun <T> swapAll(vararg a: Box<T>) {}
fun <T> three(n: Int, a: Box<T>, b: List<Box<T>>) {}
fun <T> put(a: Box<T>, b: T) { a.v = b }
fun <T> Box<T>.ext(o: Box<T>) {}
fun <T> one(a: Box<T>, b: List<T>) {}
fun mix(b: Box<*>, c: Box<*>, l: List<Box<*>>, x: Any) {
    b.nest { swap(it, c) }
    b.nest { swap(c, it) }
    b.nest { it.from(c) }
    b.nest { c.from(it) }
    b.nest { Pr(it, c) }
    b.nest { Pr(it, c); 1 }
    b.nest { val z = Pr(it, c); 1 }
    b.nest { swapAll(it, c) }
    b.nest { swapAll(c, it) }
    b.nest { swapAll(it, it, c) }
    b.nest { three(1, it, listOf(c)) }
    b.nest { swap(it, b) }
    b.nest { swap(it, l[0]) }
    b.nest { swap(it, c!!) }
    b.nest { swap(it, c ?: it) }
    b.nest { swap(it, x as Box<*>) }
    b.nest { if (x is Box<*>) swap(it, x) }
    for (e in l) b.nest { swap(it, e) }
    l.forEach { e -> b.nest { swap(it, e) } }
    b.nest { run { swap(it, c) } }
    b.nest { p -> c.nest { q -> swap(p, q) } }
    b.nest { p -> c.nest { q -> p.from(q) } }
    b.nest { p -> c.nest { q -> p.set(q.v) } }
    b.nest { p -> c.nest { q -> put(p, q.v) } }
    b.nest { put(it, c.v) }
    b.nest { it.ext(c) }
    b.nest { c.ext(it) }
    b.nest { one(it, listOf(c.v)) }
    b.nest { one(it, listOf(1)) }
    b.nest { it.set(1) }
    b.nest { val y: Box<Any?> = it }
    b.nest { it.v = c.v }
}
fun num(b: Box<out Number>, c: Box<out Number>, d: Box<in Int>, e: Box<in Int>) {
    b.nest { swap(it, c) }
    b.nest { it.from(c) }
    d.nest { swap(it, e) }
    d.nest { it.from(e) }
    d.nest { e.from(it) }
}
fun same(b: Box<*>) {
    b.nest { one(it, listOf(it.v)) }
    b.nest { val y = it; swap(it, y) }
    b.nest { it.v = it.v }
}
fun main() {}
// CASE: what a lambda takes is of another value
// NAMES:
class Box<T>(var v: T)
fun <T> up(b: Box<T>, f: (T) -> T): T = f(b.v)
fun a(b: Box<in Number>) = up(b) { null }
fun b(b: Box<out Number?>) = up(b) { null }
fun c(b: Box<*>) = up(b) { null }
fun d(b: Box<in Number?>) = up(b) { val x: Number? = null; x }
fun e(b: Box<in Number>) = up(b) { val x: Number? = null; x }
fun f(b: Box<in String?>) = up(b) { if (it == null) null else 1 }
fun main() {}
// CASE: bounded stars
// NAMES:
class S<T>(val f: (T) -> String, val v: T)
fun <T> show(f: (T) -> String, u: Unit, x: T): String = f(x)
fun <T> two(f: (T) -> String, x: T): String = f(x)
fun mix(a: S<*>, b: S<*>) {
    var s = a
    val next = { s = b }
    println(show(s.f, next(), s.v))
    println(two(s.f, s.v))
}
fun loc(a: S<*>, b: S<*>) {
    var s = a
    fun next() { s = b }
    println(show(s.f, next(), s.v))
}
fun main() {}
// CASE: receivers of generic extensions
// NAMES:
// ONLY JETBRAINS: Main.kt:11:50: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:11:52: RETURN_TYPE_MISMATCH
class NBox<T : Number>(val v: T) {
    fun <R> map(f: (T) -> R): R = f(v)
    fun change(f: (T) -> T): T = f(v)
    fun test(f: Test<T>) = f.of(v)
}
fun interface Test<T> { fun of(x: T): Boolean }
abstract class Shape<S : Shape<S>>(val name: String) { fun <R> with(f: (S) -> R): R = f(this as S) }
class Dot : Shape<Dot>("dot")
fun a(n: NBox<*>) = run { n.map { it.length } }
fun b(n: NBox<*>) = run { n.change { 1 } }
fun c(n: NBox<*>, o: NBox<*>) = run { n.change { o.v } }
fun d(n: NBox<*>) = run { n.map { val s: String = it; s } }
fun e(n: NBox<*>) = n.change { 1 }
fun f(n: NBox<*>) = n.map { it.length }
fun g(n: NBox<*>) = run { n.test { it > 0 } }
fun h(s: Shape<*>, t: Shape<*>) = run { s.with { it.nam } }
fun i(n: NBox<*>, o: NBox<*>) = n.map { x -> o.change { x } }
fun main() {}
// CASE: variables that change
// NAMES:
// ONLY JETBRAINS: Main.kt:20:21: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:22:22: MEMBER_PROJECTED_OUT
// ONLY OURS: Main.kt:20:14: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:20:17: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY OURS: Main.kt:22:14: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:22:17: UNRESOLVED_REFERENCE_WRONG_RECEIVER
class Box<T>(var v: T) { fun set(x: T) { v = x } }
fun <T> Box<T>.ext(o: Box<T>) { v = o.v }
fun <T> Box<T>.add(o: List<T>) { v = o[0] }
fun <T> List<T>.into(o: Box<T>) { o.v = this[0] }
fun <T> Box<T>.put1(x: T) { v = x }
fun <T> Map<T, T>.same(): Int = size
fun <T> Box<in T>.low(o: Box<T>) { v = o.v }
fun <T> Box<out T>.high(o: Box<in T>) { o.v = v }
fun <T, R> Box<T>.nest(f: (Box<T>) -> R): R = f(this)
fun bad(b: Box<*>, c: Box<*>, m: Map<*, *>, n: Box<out Number>, i: Box<in Int>, j: Box<in Int>) {
    b.ext(c); m.same()
    b.ext(b)
    n.ext(n)
    i.ext(j)
    b.add(listOf(1))
    n.add(listOf(1))
    listOf(1).into(b)
    listOf(1).into(n)
    n.put1(1)
    b.nest { it.add(listOf(1)) }
    b.nest { listOf(1).into(it) }
    b.nest { it.put1(1) }
    b.nest { it.put1(c.v) }
    i.nest { it.ext(j) }
    i.nest { j.ext(it) }
}
fun main() {}
// CASE: reads that aren't of one value
// NAMES:
// OTHER ORDER: ours reports errors in the order in which it finds them, and kotlinc sorts them by place
// ONLY JETBRAINS: Main.kt:16:39: RETURN_TYPE_MISMATCH
class Box<T>(var v: T) { fun lazy(f: () -> T) { v = f() } }
open class S<T>(val v: T, val box: Box<T>, val put: (T) -> Unit) { fun read() = v; fun list() = listOf(v); fun two(x: T, y: T) = println("$x $y") }
class N<T>(val s: S<T>)
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> gives(b: Box<U>, f: () -> List<U>) { b.v = f()[0] }
fun <U> S<U>.ext(f: () -> U) { box.v = f() }
fun <U, R> map(b: Box<U>, f: (U) -> R, g: (R) -> U) { b.v = g(f(b.v)) }
fun <U> S<U>.same() = v
fun f(s: S<*>) { gives(s.box) { listOf(s.v) } }
fun n(s: S<*>) { give(s.box) { try { s.v } finally { } } }
fun o(s: S<*>) { give(s.box) { s.let { it.v } } }
fun q(s: S<*>) { val t = s; give(t.box) { s.v } }
fun r(s: S<*>) { val t = s.v; give(s.box) { t } }
fun t(s: S<*>) { listOf(s).map { it.ext { it.v } } }
fun u(s: S<*>) { give(s.box) { s.same() } }
fun y(s: S<out S<*>>) { give(s.box) { s.v } }
class D(val s: S<*>) { fun a() { give(s.box) { s.v } }; fun b() { give(this.s.box) { this.s.v } }; fun c() { give(s.box) { this.s.v } } }
fun main() {}
// CASE: generic calls and operators around a read
// NAMES:
// ONLY JETBRAINS: Main.kt:12:64: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:12:67: RETURN_TYPE_MISMATCH
class Box<T>(var v: T) { fun lazy(f: () -> T) { v = f() } }
class S<T>(val v: T, val box: Box<T>, val o: T?) { fun list() = listOf(v); fun two(f: () -> T) {} }
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> given(b: Box<U>, f: () -> U?) { b.v = f()!! }
fun <T> id(x: T) = x
fun b(s: S<*>) { give(s.box) { s.list().first() } }
fun c(s: S<*>) { give(s.box) { s.v.also { println(it) } } }
fun d(s: S<*>) { give(s.box) { id(s.v) } }
fun e(s: S<*>) { give(s.box) { s.o!! } }
fun g(s: S<*>) { give(s.box) { s.o ?: s.v } }
fun h(s: S<*>) { give(s.box) { s.list().map { it }[0] } }
fun i(s: S<*>) { give(s.box) { for (x in s.list()) return@give x; s.v } }
fun l(s: S<*>) { give(s.box) { s.v.toString() } }
fun m(s: S<*>, a: Any?) { give(s.box) { println(s.v); a } }
fun n(s: S<*>, a: Any?) { give(s.box) { if (s.v == 1) a else s.v } }
fun o(s: S<*>) { give(s.box) { s.toString() as Any? } }
fun main() {}
// CASE: converted values
// NAMES:
class Box<T>(var v: T) { fun <R> nest(f: (Box<T>) -> R): R = f(this); fun <R> map(f: (T) -> R): R = f(v) }
fun <T, U> conv(a: Box<T>, b: Box<U>, f: (T) -> U) { b.v = f(a.v) }
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> give2(b: Box<U>, f: (Box<U>) -> U) { b.v = f(b) }
fun a(b: Box<*>, c: Box<*>) { conv(b, c) { it } }
fun b(b: Box<*>, c: Box<*>) { b.nest { z -> conv(z, c) { it } } }
fun c(b: Box<*>, c: Box<*>) { b.nest { z -> give(c) { z.v } } }
fun d(b: Box<*>, c: Box<*>) { b.map { z -> give(c) { z } } }
fun e(b: Box<*>, c: Box<*>) { b.map { z -> give2(c) { z } } }
fun f(b: Box<*>, c: Box<*>) { b.map { z -> give2(c) { it.v } } }
fun g(b: Box<*>, c: Box<*>) { give(c) { b.v } }
fun h(b: Box<*>, c: Box<*>) { b.map { z -> give(c) { 1 } } }
fun i(b: Box<*>, c: Box<*>) { b.map { z -> c.nest { it.v = z } } }
fun j(b: Box<*>, c: Box<*>) { b.map { z -> c.nest { give(it) { z } } } }
fun k(b: Box<out Number>, c: Box<out Number>) { b.map { z -> give(c) { z } } }
fun l(b: Box<Int>, c: Box<out Number>) { b.map { z -> give(c) { z } } }
fun m(b: Box<*>, c: Box<in Int>) { b.map { z -> give(c) { z } } }
fun n(b: Box<*>, c: Box<in Any>) { b.map { z -> give(c) { z } } }
fun o(b: Box<out Int>, c: Box<in Int>) { b.map { z -> give(c) { z } } }
fun main() {}
// CASE: references of Java
// NAMES:
// ONLY OURS: Main.kt:21:54: RETURN_TYPE_MISMATCH
import java.util.concurrent.atomic.AtomicReference
import java.util.function.UnaryOperator
fun interface KU<T> { fun of(x: T): T }
class Box<T>(var v: T)
fun <T> raise(r: AtomicReference<T>, f: UnaryOperator<T>) = r.updateAndGet(f)
fun <T> raise2(r: AtomicReference<T>, f: (T) -> T) = r.set(f(r.get()))
fun <T> raise3(r: Box<T>, f: UnaryOperator<T>) { r.v = f.apply(r.v) }
fun <T> raise4(r: Box<T>, f: KU<T>) { r.v = f.of(r.v) }
fun <T> raise5(r: Box<T>, f: (T) -> T) { r.v = f(r.v) }
fun a(r: AtomicReference<in Int>) { raise(r) { "a" } }
fun b(r: AtomicReference<in Int>) { raise2(r) { "a" } }
fun c(r: Box<in Int>) { raise3(r) { "a" } }
fun d(r: Box<in Int>) { raise4(r) { "a" } }
fun e(r: Box<in Int>) { raise5(r) { "a" } }
fun f(r: AtomicReference<*>) { raise(r) { "a" } }
fun g(r: Box<*>) { raise3(r) { "a" } }
fun h(r: AtomicReference<in Int>) { r.updateAndGet { "a" } }
fun i(r: AtomicReference<*>) { r.updateAndGet { "a" } }
fun j(r: AtomicReference<out Number>) { r.updateAndGet { 1 } }
fun k(r: AtomicReference<in Int>) { raise(r) { 1 } }
fun l(r: AtomicReference<in Int>) { r.updateAndGet { 1 } }
fun m(r: AtomicReference<in Int>) { raise(r) { it } }
fun main() {}
// CASE: references to the members of a value
// NAMES:
// ONLY JETBRAINS: Main.kt:12:34: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:21:36: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:12:31: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:21:44: INAPPLICABLE_CANDIDATE
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>, val put: (T) -> Unit, val get: () -> T) { fun read() = v; fun list() = listOf(v); fun take(x: T) = println("took $x") }
fun <T> S<T>.ext() = v
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> gives(b: Box<U>, f: () -> List<U>) { b.v = f()[0] }
fun <U> pipe(f: () -> U, g: (U) -> Unit) { g(f()) }
fun one() = 1
fun a(s: S<*>, t: S<*>) { pipe(s::v, t.put) }
fun b(s: S<*>, t: S<*>) { pipe(s::read, t::take) }
fun c(s: S<*>, t: S<*>) { give(s.box, t::v) }
fun d(s: S<out Number>) { give(s.box, ::one); pipe(::one, s::take) }
fun e(s: S<*>) { gives(s.box, s::v) }
fun f(s: S<*>) { give(s.box, s::ext) }
fun g(s: S<*>) { give(s.box, s::list) }
fun h(s: S<*>) { give(s.box) { s.get }; give(s.box, s::get) }
fun i(s: S<*>, t: S<*>) { give(s.box) { t.get() } }
var top: S<*> = S(1, Box(1), { }, { 1 })
fun j() { give(top.box, top::v) }
fun k(s: S<*>) { var x = s; x = S("", Box(""), { }, { "" }); give(x.box, x::v) }
fun l(s: S<*>) { var x = s; val f = { x = s }; f(); give(x.box, x::v) }
fun m(s: S<*>) { s.take(3); pipe({ 3 }, s::take) }
// CASE: references to its extensions
// NAMES:
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>, val put: (T) -> Unit)
fun <T> S<T>.ext() = v
val <T> S<T>.prop: T get() = v
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun a(s: S<*>) { give(s.box, s::prop) }
fun b(s: S<*>) { give(s.box, s::ext) }
// CASE: lambdas in an argument
// NAMES:
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>)
fun <U> put(b: Box<U>, x: U) { b.v = x }
fun a(s: S<*>, t: S<*>) { put(s.box, run { t.v }) }
fun b(s: S<*>) { put(s.box, run { 1 }) }
fun c(s: S<*>) { put(s.box, listOf(s).map { it.v }[0]) }
fun d(s: S<*>) { put(s.box, if (true) run { s.v } else run { 1 }) }
fun e(s: S<out Number>) { put(s.box, run { 1 }); put(s.box, run { s.v.toInt() }) }
fun f(s: S<*>) { put(s.box, s.let { it.v }) }
// CASE: branches and jumps
// NAMES:
// ONLY JETBRAINS: Main.kt:10:47: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:11:50: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:16:44: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:17:66: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:27:32: NULL_FOR_NONNULL_TYPE
// ONLY JETBRAINS: Main.kt:30:30: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:10:40: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:11:42: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:16:32: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:17:71: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:22:32: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:27:32: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:30:44: RETURN_TYPE_MISMATCH
class Box<T>(var v: T) { fun put(x: T) { v = x }; fun upd(f: (T) -> T) { v = f(v) } }
class S<T>(var v: T, val box: Box<T>, val f: (T) -> T, val o: S<T>?) { fun read() = v; fun next(): S<T> = this; fun pair() = v to v; fun <R> run2(g: (T) -> R) = g(v) }
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> put(b: Box<U>, x: U) { b.v = x }
fun <U> three(a: Box<U>, f: (U) -> U, g: () -> U) { a.v = f(g()) }
fun a(s: S<*>) { give(s.box) { s.o!!.v } }
fun b(s: S<*>) { give(s.box) { s.next().v } }
fun c(s: S<*>) { give(s.box) { s.pair().first } }
fun d(s: S<*>, t: S<*>) { three(s.box, s.f) { s.v }; three(s.box, t.f) { s.v } }
fun e(s: S<*>, t: S<*>) { three(s.box, s.f) { t.v } }
fun f(s: S<*>, t: S<*>) { three(s.box, { it }) { t.v } }
fun g(s: S<*>, t: S<*>) { three(s.box, { t.v }) { s.v } }
fun h(s: S<*>, t: S<*>) { give(s.box) { if (s === t) s.v else t.v } }
fun i(s: S<*>, t: S<*>) { give(s.box) { when { s === t -> s.v; else -> { t.read() } } } }
fun j(s: S<*>, t: S<*>) { give(s.box) { try { s.v } catch (e: Exception) { t.v } } }
fun k(s: S<*>) { give(s.box) { return@give 1 } }
fun l(s: S<*>, t: S<*>) { give(s.box) { if (s === t) return@give t.v; s.v } }
fun m(s: S<*>) { give(s.box) { s.run2 { it } } }
fun n(s: S<*>) { give(s.box) { s.run2 { 1 } } }
fun o(s: S<*>, t: S<*>) { s.run2 { x -> give(t.box) { x } } }
fun p(s: S<*>) { s.run2 { x -> give(s.box) { x } } }
fun q(s: S<*>) { s.box.upd { s.v } }
fun r(s: S<*>) { give(s.box) { s.v!! } }
fun t(s: S<*>) { give(s.box) { s.v ?: s.v } }
fun u(s: S<*>) { give(s.box) { (s.v) } }
fun v(s: S<*>) { give(s.box) { s.v as Any } }
fun w(s: S<*>) { give(s.box) { null } }
fun x(s: S<out Int>) { give(s.box) { s.v + 1 } }
fun y(s: S<*>) { give(s.box, fun() = s.v) }
fun z(s: S<*>) { give(s.box, fun(): Any? { return s.v }) }
// CASE: maps and lists of a library
// NAMES:
// OTHER ORDER: ours reports errors in the order in which it finds them, and kotlinc sorts them by place
// ONLY JETBRAINS: Main.kt:8:32: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:14:64: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:8:41: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:10:58: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:16:72: RETURN_TYPE_MISMATCH
import java.util.concurrent.atomic.AtomicReference
class Box<T>(var v: T)
class M<K, V>(val m: MutableMap<K, V>, val k: K, val v: V, val bk: Box<K>, val bv: Box<V>) { fun entry() = Box(k); fun both(k: K, v: V) { m[k] = v } }
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <K, V> all(m: MutableMap<K, V>, k: () -> K, v: () -> V) { m[k()] = v() }
fun <U> both(a: Box<U>, b: Box<U>) { a.v = b.v }
fun a(m: M<*, *>) { all(m.m, { m.k }, { m.v }) }
fun b(m: M<*, *>) { all(m.m, { m.v }, { m.v }) }
fun c(m: M<*, *>) { all(m.m, { m.k }, { m.k }) }
fun d(m: M<String, *>) { all(m.m, { "a" }, { m.v }); all(m.m, { 1 }, { m.v }) }
fun e(m: M<*, *>) { both(m.bk, m.bk); both(m.bk, m.bv) }
fun f(m: M<*, *>) { both(m.bk, m.entry()) }
fun g(m: M<*, Int>) { all(m.m, m::k, m::v); all(m.m, m::v, m::v) }
fun h(m: MutableMap<*, *>) { m.entries.forEach { e -> all(m, { e.key }, { e.value }) } }
fun i(m: MutableList<*>) { m.add(m[0]) ; m.forEach { m.add(it) } }
fun j(r: AtomicReference<*>) { r.updateAndGet { it }; r.updateAndGet { r.get() }; r.updateAndGet { 1 } }
fun k(r: AtomicReference<out Number>) { r.accumulateAndGet(r.get()) { a, b -> a } }
fun l(l: MutableList<out Number>) { l.replaceAll { it }; l.replaceAll { 1 }; l.sortWith { a, b -> a.toInt() - b.toInt() } }
fun n(m: MutableMap<String, *>) { m.replaceAll { k, v -> v }; m.replaceAll { k, v -> k } }
fun o(l: MutableList<*>) { l.sortBy { it.hashCode() }; l.removeAll { it == null }; l.fill(l[0]) }
fun p(c: Comparator<*>, l: List<*>) { l.sortedWith(c) }
fun q(a: Array<*>) { a.fill(a[0]); a.sortBy { it.hashCode() }; a.map { it }.first().hashCode() }
// CASE: entries of a map
// NAMES:
// ONLY JETBRAINS: Main.kt:7:85: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:10:64: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:11:57: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:12:31: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:13:44: RETURN_TYPE_MISMATCH
fun <K, V> all(m: MutableMap<K, V>, k: () -> K, v: () -> V) { m[k()] = v() }
fun <V> one(m: MutableMap<*, V>, v: () -> V) { }
fun <K> two(m: MutableMap<K, *>, v: () -> K) { }
class En<A, B>(val a: A, val b: B)
class Mp<A, B>(val es: List<En<A, B>>, val e: En<A, B>)
fun <A, B> mk(m: Mp<A, B>, a: () -> A, b: () -> B) { }
fun h(m: MutableMap<*, *>, n: MutableMap<*, *>) { m.entries.forEach { e -> all(n, { e.key }, { e.value }) } }
fun h1(m: MutableMap<*, *>, n: MutableMap<*, *>) { m.entries.forEach { e -> one(n, { e.value }) } }
fun h2(m: MutableMap<*, *>, n: MutableMap<*, *>) { m.entries.forEach { e -> two(n, { e.key }) } }
fun h3(m: Mp<*, *>, n: Mp<*, *>) { m.es.forEach { e -> mk(n, { e.a }, { e.b }) } }
fun h4(m: Mp<*, *>, n: Mp<*, *>) { val e = m.e; mk(n, { e.a }, { e.b }) }
fun h5(n: Mp<*, *>) { mk(n, { "" }, { 1 }) }
fun h6(m: Mp<*, *>, n: Mp<*, *>) { mk(n, { m.e.a }, { m.e.b }) }
// CASE: properties of a library's class
// NAMES:
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>) { fun pair2(): Pair<T, T> = Pair(v, v) }
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> put(b: Box<U>, x: U) { b.v = x }
fun <K, V> show(e: MutableMap.MutableEntry<K, V>, k: K, v: V) { e.setValue(v) }
fun a(s: S<*>, t: S<*>) { give(s.box) { t.pair2().first } }
fun b(s: S<*>, t: S<*>) { put(s.box, t.pair2().first) }
fun c(a: MutableMap.MutableEntry<*, *>, b: Map.Entry<*, *>) { show(a, a.key, b.value) }
fun d(a: MutableMap.MutableEntry<*, *>) { show(a, a.key, a.value); show(a, a.key, a.key) }
fun e(p: Pair<*, *>, q: Pair<Box<*>, Box<*>>) { put(q.first, q.second.v) }
fun f(p: Pair<Box<*>, Box<*>>) { put(p.first, p.first.v) }
// CASE: function values
// NAMES:
// OTHER ORDER: ours reports errors in the order in which it finds them, and kotlinc sorts them by place
// ONLY OURS: Main.kt:9:38: MEMBER_PROJECTED_OUT
// ONLY OURS: Main.kt:11:45: MEMBER_PROJECTED_OUT
interface Ser<T> { fun enc(x: T): String }
class Fld<T>(val ser: Ser<T>, val def: () -> T, val conv: (T) -> T, val mk: () -> List<T>, val v: T)
fun <T> enc(s: Ser<T>, x: T) = s.enc(x)
fun <T> en2(s: Ser<T>, x: List<T>) = s.enc(x[0])
fun a(f: Fld<*>, g: Fld<*>) { enc(f.ser, g.def()) }
fun b(f: Fld<*>, g: Fld<*>) { enc(f.ser, f.mk()) }
fun c(f: Fld<*>, g: Fld<*>) { en2(f.ser, g.mk()) }
fun d(f: Fld<*>, g: Fld<*>) { enc(f.ser, f.def) }
fun e(f: Fld<*>, g: Fld<*>) { f.conv(f.v) }
fun h(f: Fld<*>, g: Fld<*>) { f.conv(g.v); f.conv(1) }
fun i(f: Fld<*>, g: Fld<*>) { f.conv.invoke(f.v) }
// CASE: values that an open type argument takes
// NAMES:
// ONLY JETBRAINS: Main.kt:6:88: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:31:55: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:35:48: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:36:73: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:31:50: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:31:57: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:35:43: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:35:50: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:36:68: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:36:75: RETURN_TYPE_MISMATCH
class Box<T>(var v: T) { fun get() = v }
class S<T>(val v: T, val box: Box<T>, val o: T?, val ml: MutableList<T>, val l: List<T>)
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> pk(b: Box<U>, x: U): Box<U> = b
fun <U> three(a: Box<U>, n: Int, b: Box<U>) { a.v = b.v }
fun a(a: S<*>, b: S<*>) { var s = a; three(pk(s.box, s.v), run { s = b; 1 }, pk(s.box, s.v)) }
fun b(b: Box<in String>, x: Any?) { give(b) { x } }
fun <T> c(b: Box<in String>, x: T) { give(b) { x } }
fun d(b: Box<in String>, t: S<in String>, u: S<*>, w: Box<in Int>) { give(b) { t.v } }
fun e(b: Box<in String>, u: S<*>) { give(b) { u.v } }
fun f(b: Box<in String>, w: Box<in Int>) { give(b) { w.v } }
fun g(b: Box<in String>, t: S<in String>) { give(b, t::v) }
fun h(b: Box<in List<String>>, l: List<Any?>, m: List<*>) { give(b) { l } }
fun i(b: Box<in List<String>>, m: List<*>) { give(b) { m } }
fun j(b: Box<in (Int) -> Unit>, f: (String) -> Unit) { give(b) { f } }
class V<K, W>(val bk: Box<K>, val bw: Box<W>, val k: K) { fun <R> ok(f: (K) -> R): R = f(k) }
fun <A, B> two(a: Box<A>, b: Box<B>, f: (A) -> B) { b.v = f(a.v) }
fun k(p: V<*, *>) { two(p.bk, p.bw) { it } }
fun l(p: V<*, *>) { two(p.bk, p.bw) { p.k } }
fun m(p: V<*, *>) { p.ok { x -> give(p.bw) { x } } }
fun n(p: V<out Number, in Int>) { two(p.bk, p.bw) { it } }
val fs = mutableListOf<() -> Unit>()
fun <U> defer(b: Box<U>, f: () -> U) { fs += { b.v = f() } }
fun o(a: S<*>, b: S<*>) { var s = a; defer(s.box) { s.v }; s = b }
fun p(l: List<S<*>>) { var s = l[0]; for (x in l) { s = x; give(s.box) { s.v } } }
fun q(a: S<*>, b: S<*>) { var s = a; defer(s.box) { run { s.v } }; s = b }
fun r(s: S<*>) { give(s.box) { s.o } }
fun t(s: S<out Any?>) { give(s.box) { s.o } }
fun <U, R> wit(b: Box<U>, f: (Box<U>) -> R): R = f(b)
fun <T, R> use(l: MutableList<T>, f: (MutableList<T>) -> R) = f(l)
fun u(s: S<*>, t: S<*>) { wit(s.box) { b -> give(b) { t.v } } }
fun v(s: S<*>, t: S<*>) { use(s.ml) { it.addAll(t.l) } }
fun w(s: S<*>, t: S<*>) { use(s.ml) { it.add(t.v) }; use(s.ml) { it.add(1) } }
fun x(s: S<*>) { use(s.ml) { it.add(s.o) } }
fun y(p: V<*, *>) { wit(p.bw) { b -> give(b) { p.k } } }
fun z(a: S<*>, b: S<*>) { var s = a; wit(s.box) { x -> s = b; give(x) { s.v } } }
fun ok(b: Box<in String>, c: Box<in Long>, d: Box<in Any>) { give(b) { "a" }; give(c) { 1 }; give(c) { 1L }; give(d) { 1 }; give(b) { if (b == c) "a" else error("") } }
fun cast(s: S<*>, t: S<*>) { if (t.v is Int) give(s.box) { t.v }; if (s.v is Int) give(s.box) { 1 } }
// CASE: a stored lambda and a variable that is assigned later
// NAMES:
// ONLY JETBRAINS: Main.kt:8:68: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:11:74: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:12:84: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:13:85: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:14:68: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:15:62: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:8:63: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:8:70: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:11:69: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:11:76: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:12:79: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:12:86: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:13:80: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:13:87: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:14:63: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:14:70: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:15:57: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:15:64: RETURN_TYPE_MISMATCH
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>, val ml: MutableList<T>, val l: List<T>)
val fs = mutableListOf<() -> Unit>()
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> later(b: Box<U>, f: (Box<U>) -> Unit) { fs += { f(b) } }
fun <U> laterl(b: MutableList<U>, f: (MutableList<U>) -> Unit) { fs += { f(b) } }
inline fun <U> now(b: Box<U>, f: (Box<U>) -> Unit) { f(b) }
fun a(a: S<*>, b: S<*>) { var s = a; later(s.box) { x -> give(x) { s.v } }; s = b }
fun b(a: S<*>, b: S<*>) { var s = a; laterl(s.ml) { x -> x.addAll(s.l) }; s = b }
fun c(a: S<*>, b: S<*>) { var s = a; laterl(s.ml) { it.add(s.v) }; s = b }
fun d(a: S<*>, b: S<*>) { var s = a; now(s.box) { x -> fs += { give(x) { s.v } } }; s = b }
fun e(a: S<*>, b: S<*>) { var s = a; now(s.box) { x -> for (i in 0..1) { give(x) { s.v }; s = b } } }
fun f(a: S<*>, b: S<*>) { var s = a; now(s.box) { x -> if (a == b) s = b; give(x) { s.v } } }
fun g(a: S<*>, b: S<*>) { var s = a; later(s.box) { x -> give(x, { s.v }) }; run { s = b } }
class H(var s: S<*>) { fun h() { now(s.box) { x -> give(x) { s.v } } } }
// CASE: a lambda that assigns the variable
// NAMES:
// ONLY JETBRAINS: Main.kt:17:102: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:16:60: ARGUMENT_TYPE_MISMATCH
class Box<T>(var v: T) { fun set(x: T) { v = x } }
class S<T>(val v: T, val box: Box<T>, val ml: MutableList<T>, val l: List<T>)
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
inline fun <U> igive(b: Box<U>, f: () -> U) { b.v = f() }
inline fun <U> now(b: Box<U>, f: (Box<U>) -> Unit) { f(b) }
inline fun <U> two(f: () -> Unit, b: Box<U>, x: U) { f(); b.v = x }
fun <U> pk(b: Box<U>, x: U): Box<U> = b
fun <U> three(a: Box<U>, n: Int, b: Box<U>) { a.v = b.v }
fun a(a: S<*>, b: S<*>) { var s = a; now(s.box) { s = b; it.set(s.v) } }
fun b(a: S<*>, b: S<*>) { var s = a; now(s.box) { run { s = b }; it.set(s.v) } }
fun c(a: S<*>, b: S<*>, c: Boolean) { var s = a; now(s.box) { if (c) s = b; it.set(s.v) } }
fun d(a: S<*>, b: S<*>) { var s = a; now(s.box) { for (i in 0..1) { it.set(s.v); s = b } } }
fun e(a: S<*>, b: S<*>) { var s = a; a.let { now(s.box) { s = b; it.set(s.v) } } }
fun f(a: S<*>, b: S<*>) { var s = a; now(s.box) { s = b; listOf(1).forEach { x -> it.set(s.v) } } }
fun g(a: S<*>, b: S<*>) { var s = a; igive(s.box) { s = b; s.v } }
fun h(a: S<*>, b: S<*>) { var s = a; two({ s = b }, s.box, s.v) }
fun i(a: S<*>, b: S<*>) { var s = a; three(pk(s.box, s.v), run { run { s = b }; 1 }, run { pk(s.box, s.v) }) }
fun j(a: S<*>, b: S<*>) { var s = a; fun ch() { s = b }; now(s.box) { ch(); it.set(s.v) } }
fun k(a: S<*>, b: S<*>) { var s = a; with(s.ml) { s = b; addAll(s.l) } }
fun l(a: S<*>, b: S<*>) { var s = a; s.ml.let { m -> s = b; m.addAll(s.l) } }
fun m(a: S<*>, b: S<*>) { var s = a; igive(s.box) { val o = object { init { s = b } }; s.v } }
// CASE: values of a smart cast to another class
// NAMES:
// ONLY JETBRAINS: Main.kt:9:65: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:18:65: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:9:60: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:9:67: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:18:60: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:18:67: RETURN_TYPE_MISMATCH
class Box<T>(var v: T) { fun set(x: T) { v = x } }
open class S<T>(val v: T, val box: Box<T>, val l: List<T>, val ml: MutableList<T>)
class P<A, B>(val a: A, b: B, bb: Box<B>, val al: List<A>, val bl: List<B>) : S<B>(b, bb, bl, mutableListOf())
class Q<B>(val q: B, b: B, bb: Box<B>) : S<B>(b, bb, listOf(b), mutableListOf())
inline fun <U> now(b: Box<U>, f: (Box<U>) -> Unit) { f(b) }
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> use(b: MutableList<U>, f: (MutableList<U>) -> Unit) { f(b) }
fun a1(s: S<*>) { now(s.box) { x -> if (s is P<*, *>) x.set(s.v) } }
fun a2(s: S<*>) { now(s.box) { x -> if (s is P<*, *>) give(x) { s.v } } }
fun a3(s: S<*>) { use(s.ml) { x -> if (s is P<*, *>) x.addAll(s.l) } }
fun a4(s: S<*>) { use(s.ml) { x -> if (s is P<*, *>) x.addAll(s.bl) } }
fun a5(s: S<*>) { now(s.box) { x -> if (s is Q<*>) x.set(s.v) } }
fun a6(s: S<*>) { now(s.box) { x -> if (s is Q<*>) x.set(s.q) } }
fun a7(s: S<*>) { if (s is Q<*>) now(s.box) { x -> x.set(s.q) } }
fun a8(s: S<*>) { if (s is Q<*>) give(s.box) { s.q } }
fun a9(s: S<*>) { if (s is P<*, *>) give(s.box) { s.a } }
fun b1(s: S<*>) { now(s.box) { x -> if (s is P<*, *>) x.set(s.a) } }
fun b2(s: S<*>) { now(s.box) { x -> if (s is P<*, *>) give(x) { s.a } } }
fun b3(s: S<*>) { use(s.ml) { x -> if (s is P<*, *>) x.addAll(s.al) } }
// CASE: numbers for an in projection
// NAMES:
class Box<T>(var v: T)
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun f1(b: Box<in Int>, l: Long) { give(b) { l } }
fun f2(b: Box<in Long>, i: Int) { give(b) { i } }
fun f3(b: Box<in Long>, i: Int) { give(b) { i + 1 } }
fun f4(b: Box<in Long>, s: String) { give(b) { s.length } }
fun f5(b: Box<in UByte>, u: UInt) { give(b) { u } }
fun f6(b: Box<in Byte>, i: Short) { give(b) { i } }
fun f7(b: Box<in Double>, i: Int) { give(b) { i } }
fun f8(b: Box<in Double>) { give(b) { 1 } }
fun f9(b: Box<in Long>) { give(b) { 1 + 2 } }
fun g1(b: Box<in Long>) { give(b) { 1 } }
fun g2(b: Box<in UByte>) { give(b) { 1u } }
fun g3(b: Box<in Byte>) { give(b) { -1 } }
// CASE: literals for an in projection
// NAMES:
class Box<T>(var v: T)
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> put(b: Box<U>, x: U) { b.v = x }
fun a(b: Box<in Double>) { give(b) { 1 } }
fun b(b: Box<in Float>) { give(b) { 1 } }
fun c(b: Box<in String>) { give(b) { 1 } }
fun d(b: Box<in UInt>) { give(b) { 1 } }
fun e(b: Box<in Int>) { give(b) { 1u } }
fun f(b: Box<in Double>) { put(b, 1) }
fun g(b: Box<in String>) { put(b, 1) }
fun h(b: Box<in UInt>) { put(b, 1) }
fun i(b: Box<in Int>) { give(b) { 1L } }
fun j(b: Box<in Boolean>) { give(b) { 1 } }
fun k(b: Box<in Byte>) { give(b) { 1000 } }
fun l(b: Box<in Float>) { give(b) { 1.0 } }
fun m(b: Box<in Char>) { give(b) { 1 } }
// CASE: nulls of a captured type
// NAMES:
// ONLY JETBRAINS: Main.kt:3:38: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:4:30: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:5:37: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:6:40: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY OURS: Main.kt:3:48: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:4:40: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:5:35: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:38: ARGUMENT_TYPE_MISMATCH
class Box<T>(var v: T)
fun <T> feed(b: Box<T>, f: (T) -> Int) = f(b.v)
fun a(b: Box<in Number>) = feed(b) { x: Any -> x.hashCode() }
fun b(b: Box<*>) = feed(b) { x: Any -> x.hashCode() }
fun c(b: Box<out Any?>) = feed(b) { x: Any -> x.hashCode() }
fun d(b: Box<out String?>) = feed(b) { x: String -> x.length }
fun e(b: Box<out String?>) = feed(b) { x: Any -> 1 }
fun f(b: Box<out String>) = feed(b) { x: Any -> 1 }
fun g(b: Box<*>) = feed(b) { x: Any? -> 1 }
// CASE: a call in a lambda that needs a captured type
// NAMES:
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>) { fun <R> run2(g: (T) -> R) = g(v) }
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <R> rn(f: () -> R): R = f()
fun <T> id(x: T) = x
fun a(s: S<*>) { give(s.box) { s.run2 { 1 } } }
fun b(s: S<*>) { give(s.box) { rn { 1 } } }
fun c(s: S<*>) { give(s.box) { id(1) } }
fun d(s: S<*>) { give(s.box) { run { "a" } } }
fun e(s: S<*>) { give(s.box) { s.run2 { "a" } } }
fun f(s: S<*>) { give(s.box) { s.v.let { 1 } } }
fun g(s: S<*>) { give(s.box) { s.run2 { x -> x } } }
fun h(s: S<*>, t: S<*>) { give(s.box) { t.run2 { it } } }
fun i(s: S<*>, t: S<*>) { give(s.box) { t.v.let { it } } }
fun j(s: S<*>) { give(s.box) { val r = s.run2 { 1 }; r } }
// CASE: calls beside a captured type
// NAMES:
// ONLY JETBRAINS: Main.kt:14:48: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:15:41: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:14:55: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:15:50: RETURN_TYPE_MISMATCH
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>) { fun <R> run2(g: (T) -> R) = g(v); fun <R> run3(g: () -> R): R = g(); fun <R> run4(x: R) = x; fun <R> run5(g: (T) -> R): R = g(v) }
class P { fun <R> run2(g: () -> R) = g(); fun <R> run6(g: (Int) -> R): R = g(1) }
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun a(s: S<*>) { give(s.box) { s.run2 { 1 } } }
fun b(s: S<*>) { give(s.box) { s.run3 { 1 } } }
fun c(s: S<*>) { give(s.box) { s.run4(1) } }
fun d(s: S<*>) { give(s.box) { s.run5 { "a" } } }
fun e(s: S<*>, p: P) { give(s.box) { p.run2 { "a" } } }
fun f(s: S<*>, p: P) { give(s.box) { p.run6 { "a" } } }
fun g(s: S<*>, p: S<Int>) { give(s.box) { p.run2 { "a" } } }
fun h(s: Box<*>, p: S<Int>) { give(s) { p.run2 { "a" } } }
fun i(s: Box<*>, p: S<*>) { give(s) { p.run2 { "a" } } }
fun j(s: Box<out Number>, p: S<*>) { give(s) { p.run2 { "a" } } }
fun k(s: Box<Int>, p: S<*>) { give(s) { p.run2 { "a" } } }
fun l(s: S<*>) { give(s.box) { s.run2 { x: Any? -> "a" } } }
fun <W> two(b: Box<W>, x: W) {}
fun m(s: S<*>) { two(s.box, s.run2 { 1 }) }
fun n(s: S<*>) { two(s.box, s.v.let { 1 }) }
fun o(s: S<Int>, p: S<*>) { val x: String = p.run2 { 1 } }
// CASE: references to parts of one value
// NAMES:
// OTHER ORDER: ours reports errors in the order in which it finds them, and kotlinc sorts them by place
// A reference reads the captured type of the value that it is a part of.
class S<T>(val box: MutableList<T>, val other: G<T>, var vo: G<T>)
fun <T> give(b: MutableList<T>, f: () -> T) { b.add(f()) }
class G<T>(val v: T) { fun get(): T = v; val p: T get() = v }
fun a1(s: S<*>, t: S<*>) { give(s.box, t.other::get) }
fun a2(s: S<*>) { give(s.box, s.other::get) }
fun a3(s: S<*>, a: G<*>) { give(s.box, a::get) }
fun a4(s: MutableList<*>, a: G<*>) { give(s, a::get) }
fun a5(s: S<*>) { give(s.box, s.vo::get) }
fun a6(s: S<out Number>) { give(s.box, s.other::get) }
fun a7(s: S<out Number>, t: S<out Number>) { give(s.box, t.other::p) }
fun a8(s: S<*>) { val o = s.other; give(s.box, o::get) }
fun a9(s: S<*>) { val b = s.box; give(b, s.other::get) }
fun m(): S<*> = TODO()
fun a10() { give(m().box, m().other::get) }
fun a11(s: S<*>) { buildList { add(1); give(s.box, s.other::get) } }
fun a12(s: S<*>, t: S<*>) { buildList { add(1); give(s.box, t.other::get) } }
