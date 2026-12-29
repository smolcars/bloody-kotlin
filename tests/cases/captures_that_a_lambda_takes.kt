// CASE: what a lambda takes from a projection is of one type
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
fun good(b: Box<*>) {
    b.nest { swap(it, it) }
    b.nest { it.from(it) }
    b.nest { Pr(it, it) }
    b.nest { put(it, it.v) }
    b.nest { it.set(it.v) }
    b.nest { swapAll(it, it) }
    b.nest { it.ext(it) }
}
fun num(b: Box<out Number>, d: Box<in Int>) {
    b.nest { swap(it, it) }
    d.nest { swap(it, it) }
    d.nest { it.set(1) }
    d.nest { put(it, 1) }
    d.nest { it.v = 1 }
    d.nest { one(it, listOf(1)) }
}
fun main() {
    val b = Box("a"); good(b); println(b.v)
    val i = Box<Any>(3); num(Box(2), i); println(i.v)
}
// CASE: values of Java's classes that can be null
import java.util.concurrent.atomic.AtomicReference
import java.util.Optional
fun <T> feed(r: AtomicReference<T>, f: (T) -> String): String = f(r.get())
fun <T> same(r: AtomicReference<T>, f: (T) -> T): T = f(r.get())
fun <T, R> two(r: AtomicReference<T>, f: (T) -> R): R = f(r.get())
fun num(r: AtomicReference<out Number?>) {
    println(feed(r) { it.toInt().toString() })
    println(feed(r) { it.toString() })
    println(feed(r) { it?.toInt().toString() })
    println(feed(r) { x -> if (x == null) "null" else "$x" })
    println(feed(r) { val n: Number = it; "$n" })
    println(two(r) { it }.toInt())
    println(same(r) { it })
}
fun str(r: AtomicReference<out String?>) {
    println(feed(r) { it })
    println(feed(r) { it.length.toString() })
    println(feed(r) { val s: String = it; s })
    println(two(r) { it.map { c -> c + 1 } })
}
fun int(r: AtomicReference<out Int?>) {
    println(two(r) { it + 1 })
    println(two(r) { it > 1 })
    println(two(r) { it }); println(same(r) { it })
    println(feed(r) { val i: Int = it; "$i" })
    println(two(r) { if (it == 3) 4 else it })
}
fun bool(r: AtomicReference<out Boolean?>) = println(two(r) { if (it) 1 else 2 })
fun list(r: AtomicReference<out List<Int>?>) { println(two(r) { var s = 0; for (x in it) s += x; s }); println(two(r) { it.size }); println(two(r) { it[0] }) }
fun func(r: AtomicReference<out (() -> Int)?>) = println(two(r) { it() })
fun String.own() = "own $this"
fun ext(r: AtomicReference<out String?>) = println(feed(r) { it.own() })
fun <T : Any> any(r: AtomicReference<T>, f: (T) -> String) = f(r.get())
fun star(r: AtomicReference<*>) { println(feed(r) { it.toString() }); println(feed(r) { "${it.hashCode()}" }) }
fun t(f: () -> Unit) = try { f() } catch (e: Throwable) { println(e.javaClass.simpleName) }
fun main() {
    num(AtomicReference(3)); str(AtomicReference("abc")); int(AtomicReference(3)); bool(AtomicReference(true)); list(AtomicReference(listOf(1, 2))); func(AtomicReference { 5 }); ext(AtomicReference("e")); star(AtomicReference(1))
    val no = AtomicReference<Nothing?>(null)
    t { println(feed(no as AtomicReference<out Number?>) { it.toString() }) }
    t { println(feed(no as AtomicReference<out Number?>) { it.toInt().toString() }) }
    t { println(two(no as AtomicReference<out Int?>) { it }) }
    t { println(two(no as AtomicReference<out Int?>) { it + 1 }) }
    t { println(feed(no as AtomicReference<out Int?>) { val i: Int = it; "$i" }) }
    t { println(feed(no as AtomicReference<out String?>) { it.own() }) }
}
// CASE: a null for an in projection of a nullable type
class Box<T>(var v: T)
fun <T> up(b: Box<T>, f: (T) -> T): T = f(b.v)
fun <T> Box<T>.ext(f: (T) -> T): T = f(v)
fun a(b: Box<in Number?>) = up(b) { null }
fun c(b: Box<in Number?>) = up(b) { return@up null }
fun d(b: Box<in Number?>) = b.ext { null }
fun e(b: Box<in Number?>) = b.ext { if (it == null) 1 else null }
fun main() { println(a(Box("x"))); println(c(Box<Any?>(null))); println(d(Box("x"))); println(e(Box<Any?>(null))) }
// CASE: a variable that a lambda or a loop assigns
class S<T>(val f: (T) -> String, val v: T) { fun use(x: T) = f(x) }
fun <T> show(f: (T) -> String, u: Unit, x: T): String = f(x)
fun <T> two(f: (T) -> String, x: T): String = f(x)
fun ok(a: S<*>, b: S<*>) {
    var s = a
    println(two(s.f, s.v))
    s = b
    println(two(s.f, s.v))
    val t = s
    println(two(t.f, t.v))
    run { println(two(t.f, t.v)) }
    run { println(two(s.f, s.v)) }
    run { s = a; println(two(s.f, s.v)) }
}
fun later(a: S<*>, b: S<*>) {
    var s = a
    println(two(s.f, s.v))
    val next = { s = b }
    next()
}
fun loop(l: List<S<*>>) { for (s in l) println(two(s.f, s.v)); var s = l[0]; for (e in l) { println(two(s.f, s.v)); s = e } }
fun main() { ok(S({ "a$it" }, 1), S({ "b$it" }, "x")); later(S({ "a$it" }, 1), S({ "b$it" }, "x")); loop(listOf(S({ "a$it" }, 1), S({ "b$it" }, "x"))) }
// CASE: a bounded star in a nested lambda
class NBox<T : Number>(val v: T) {
    fun <R> map(f: (T) -> R): R = f(v)
    fun change(f: (T) -> T): T = f(v)
    fun test(f: Test<T>) = f.of(v)
}
fun interface Test<T> { fun of(x: T): Boolean }
abstract class Shape<S : Shape<S>>(val name: String) { fun <R> with(f: (S) -> R): R = f(this as S) }
class Dot : Shape<Dot>("dot")
fun a(n: NBox<*>) = n.map { it.toInt() }
fun b(n: NBox<*>) = n.let { it.map { x -> x.toInt() } }
fun c(n: NBox<*>) = n.let { it.map { x: Number -> x.toInt() } }
fun d(l: List<NBox<*>>) = l.map { x -> x.map { it.toInt() } }
fun e(n: NBox<*>) = n.map { x -> n.map { it.toInt() + x.toInt() } }
fun f(n: NBox<*>): Int { return n.map { it.toInt() } }
fun g(n: NBox<*>) = run { n.map { it.toInt() } }
fun h(n: NBox<*>) = listOf(1).map { n.map { it.toInt() } }
fun i(n: NBox<*>) = n.map { it }.toInt()
fun j(n: NBox<*>) = run { val r = n.map { it.toInt() }; r + 1 }
fun k(n: NBox<*>) = listOf(1).forEach { println(n.map { it.toInt() }) }
fun l(n: NBox<*>) = run { n.change { it } }.toInt()
fun m(n: NBox<*>) = run { n.test { it.toInt() > 0 } }
fun o(s: Shape<*>) = run { s.with { it.name + it.with { x -> x.name } } }
fun p(n: NBox<*>) = listOf(1).map { n.change { v -> println(v.toInt()); v } }
fun main() {
    val n = NBox(1)
    println(a(n)); println(b(n)); println(c(n)); println(d(listOf(n))); println(e(n)); println(f(n)); println(g(n)); println(h(n)); println(i(n)); println(j(n)); k(n)
    println(l(n)); println(m(n)); println(o(Dot())); println(p(n))
}
// CASE: receivers of generic extensions
class Box<T>(var v: T) { fun set(x: T) { v = x } }
fun <T> Box<T>.ext(o: Box<T>) { v = o.v }
fun <T> Box<T>.add(o: List<T>) { v = o[0] }
fun <T> List<T>.into(o: Box<T>) { o.v = this[0] }
fun <T> Box<T>.put1(x: T) { v = x }
fun <T> Map<T, T>.same(): Int = size
fun <T> Box<in T>.low(o: Box<T>) { v = o.v }
fun <T> Box<out T>.high(o: Box<in T>) { o.v = v }
fun <T, R> Box<T>.nest(f: (Box<T>) -> R): R = f(this)
fun good(b: Box<*>, m: Map<*, *>, n: Box<out Number>, i: Box<in Int>, j: Box<in Int>, x: Box<Int>) {
    i.add(listOf(1))
    listOf(1).into(i)
    i.put1(1)
    i.low(x)
    b.nest { it.ext(it) }
    b.nest { it.put1(it.v) }
    i.nest { it.add(listOf(1)) }
    i.nest { listOf(2).into(it) }
    i.nest { it.ext(it) }
    n.nest { it.ext(it) }
    println(n.v)
}
fun main() { good(Box("a"), mapOf(1 to 2), Box(3), Box(5), Box<Any>(7), Box(4)) }
// CASE: a lambda that reads the value that another argument reads
class Box<T>(var v: T) { fun lazy(f: () -> T) { v = f() } }
open class S<T>(val v: T, val box: Box<T>, val put: (T) -> Unit) { fun read() = v; fun list() = listOf(v); fun two(x: T, y: T) = println("$x $y") }
class N<T>(val s: S<T>)
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> gives(b: Box<U>, f: () -> List<U>) { b.v = f()[0] }
fun <U> S<U>.ext(f: () -> U) { box.v = f() }
fun <U, R> map(b: Box<U>, f: (U) -> R, g: (R) -> U) { b.v = g(f(b.v)) }
fun <U> S<U>.same() = v
fun a(s: S<*>) { with(s) { give(box) { v } } }
fun b(s: S<*>) { with(s) { give(box) { read() } } }
fun c(s: S<*>) { s.apply { give(box) { v } } }
fun d(s: S<*>) { s.let { give(it.box) { it.v } } }
fun e(s: S<*>) { gives(s.box) { s.list() } }
fun g(s: S<*>) { map(s.box, { it.toString() }, { s.v }) }
fun h(s: S<*>) { run { give(s.box) { s.v } } }
fun i(s: S<*>) { run { run { give(s.box) { s.v } } } }
fun j(s: S<*>) { give(s.box) { run { s.v } } }
fun k(l: List<S<*>>) { for (s in l) give(s.box) { s.v } }
fun l(l: List<S<*>>) { l.forEach { s -> give(s.box) { s.v } } }
fun m(x: Any) { if (x is S<*>) give(x.box) { x.v } }
fun p(s: S<out Number>, x: Number) { give(s.box) { s.v } }
fun w(s: S<*>) { give(s.box, s::read) }
fun x(s: S<*>) { give(s.box, s::v) }
fun z(n: N<*>) { give(n.s.box) { n.s.v } }
class E<T>(v: T, b: Box<T>) : S<T>(v, b, { }) { fun a() { give(box) { v } }; fun b(o: E<*>) { give(o.box) { o.v } } }
fun main() {
    fun s() = S(1, Box(2)) { }
    a(s()); b(s()); c(s()); d(s()); e(s()); g(s()); h(s()); i(s()); j(s()); k(listOf(s(), S("a", Box("b")) { })); l(listOf(s())); m(s()); p(S(2.5, Box(1.5)) { }, 3); w(s()); x(s()); z(N(s()))
    val t = s(); w(t); println(t.box.v); val u = N(s()); z(u); println(u.s.box.v)
    val e = E("x", Box("y")); e.a(); println(e.box.v); e.b(E(4, Box(5)))
}
// CASE: the same with properties, functions and indexes
class Box<T>(var v: T) { fun upd(f: (T) -> T) { v = f(v) }; fun lazy(f: () -> T) { v = f() } }
class S<T>(val v: T, val box: Box<T>, val put: (T) -> Unit, val get: () -> T) { fun read() = v; operator fun get(i: Int) = v }
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> pipe(f: () -> U, g: (U) -> Unit) { g(f()) }
fun a(s: S<*>) { give(s.box) { s.v } }
fun b(s: S<*>) { give(s.box) { s.read() } }
fun c(s: S<*>) { give(s.box) { s[0] } }
fun d(s: S<*>) { pipe({ s.v }, s.put) }
fun e(s: S<*>) { pipe({ s.read() }, s.put) }
fun f(s: S<out Number>) { pipe({ s.v }, s.put) }
fun h(s: S<*>, c: Boolean) { give(s.box) { if (c) return@give s.v; s.v } }
fun i(s: S<*>) { give(s.box) { println(); s.v } }
fun l(s: S<in Int>) { give(s.box) { 1 } }
fun m(s: S<*>) { give(s.box) { s.get() } }
fun n(s: S<*>) { pipe({ s.get() }, s.put) }
fun main() { val s = S(1, Box(2), { println(it) }, { 3 }); a(s); println(s.box.v); b(s); c(s); d(s); e(s); f(s); h(s, false); i(s); l(s); m(s); n(s); println(s.box.v) }
// CASE: reads by way of another member
class Box<T>(var v: T) { fun lazy(f: () -> T) { v = f() } }
class S<T>(val v: T, val box: Box<T>, val o: T?) { fun list() = listOf(v); fun two(f: () -> T) {} }
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> given(b: Box<U>, f: () -> U?) { b.v = f()!! }
fun a(s: S<*>) { give(s.box) { s.list()[0] } }
fun f(s: S<*>) { given(s.box) { s.o } }
fun j(s: S<*>) { give(s.box) { s.box.v } }
fun k(s: S<out Number>) { give(s.box) { s.list()[0] } }
fun main() { val s = S(1, Box(2), 3); a(s); println(s.box.v); f(s); j(s); k(s); println(s.box.v) }
// CASE: references to the members of the value that another argument reads
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>, val put: (T) -> Unit, val get: () -> T) { fun read() = v; fun list() = listOf(v); fun take(x: T) = println("took $x") }
fun <T> S<T>.ext() = v
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> gives(b: Box<U>, f: () -> List<U>) { b.v = f()[0] }
fun <U> pipe(f: () -> U, g: (U) -> Unit) { g(f()) }
fun <U> all(vararg f: () -> U) = f.map { it() }
fun a(s: S<*>) { pipe(s::v, s.put) }
fun b(s: S<*>) { pipe(s::read, s.put) }
fun d(s: S<out Number>) { give(s.box, s::v) }
fun e(s: S<*>) { gives(s.box, s::list) }
fun f(s: S<*>) { println(all(s::v, s::read)) }
fun g(s: S<*>) { val r = s::v; println(r()); val l = listOf(s::read, s::list); println(l.map { it() }) }
fun j(s: S<*>) { println(s.let(S<*>::read)); println(listOf(s).map(S<*>::v)) }
fun k(s: S<in Int>) { give(s.box, s::read); s.take(3); listOf(1, 2).forEach(s::take) }
fun m(s: S<*>) { give(s.box) { s.get.invoke() }; give(s.box, s.get) }
fun n(s: S<*>) { run { give(s.box, s::v) }; give(s.box, run { s::v }) }
fun main() { val s = S(1, Box(2), { println(it) }, { 3 }); a(s); b(s); d(s); e(s); f(s); g(s); j(s); k(s); m(s); n(s); println(s.box.v) }
// CASE: the same value in the lambda of an argument
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>)
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> put(b: Box<U>, x: U) { b.v = x }
fun <U> same(b: Box<U>, x: U): U = x
fun n(s: S<*>) { give(s.box, run { s::v }); put(s.box, run { s.v }); put(s.box, s.let { s.v }) }
fun o(s: S<out Number>) { println(same(s.box, run { s.v }).toInt()) }
fun main() { val s = S(1, Box(2)); n(s); println(s.box.v); o(s) }
