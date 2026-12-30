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
fun n(s: S<*>) { run { give(s.box, s::v) } }
fun main() { val s = S(1, Box(2), { println(it) }, { 3 }); a(s); b(s); d(s); e(s); f(s); g(s); j(s); k(s); m(s); n(s); println(s.box.v) }
// CASE: the same value in the lambda of an argument
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>)
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> put(b: Box<U>, x: U) { b.v = x }
fun <U> same(b: Box<U>, x: U): U = x
fun n(s: S<*>) { put(s.box, run { s.v }); put(s.box, s.let { s.v }) }
fun o(s: S<out Number>) { println(same(s.box, run { s.v }).toInt()) }
fun main() { val s = S(1, Box(2)); n(s); println(s.box.v); o(s) }
// CASE: properties of a library's class and function values
import java.util.concurrent.atomic.AtomicReference
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>) { fun pair() = v to v; fun pair2(): Pair<T, T> = Pair(v, v); val l get() = listOf(v); fun lz() = lazy { v }; fun ref() = AtomicReference(v) }
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> put(b: Box<U>, x: U) { b.v = x }
fun <K, V> show(e: Map.Entry<K, V>, k: K, v: V) = println("$e $k $v")
fun <A, B> same(p: Pair<A, B>, f: () -> A): A = f()
fun c(s: S<*>) { give(s.box) { s.pair().first } }
fun d(s: S<*>) { give(s.box) { s.pair2().first }; give(s.box) { s.lz().value } }
fun e(m: Map<*, *>) { for (e in m) { show(e, e.key, e.value) }; m.forEach { show(it, it.key, it.value) } }
fun f(p: Pair<*, *>) { println(same(p) { p.first }) }
fun g(s: S<*>) { give(s.box) { s.ref().get() } }
fun main() { val s = S(1, Box(2)); c(s); d(s); e(mapOf(1 to "a")); f(1 to 2); g(s); println(s.box.v) }
// CASE: function values beside another member
interface Ser<T> { fun enc(x: T): String }
class Fld<T>(val ser: Ser<T>, val def: () -> T, val conv: (T) -> T, val mk: () -> List<T>, val v: T) { val x get() = def }
fun <T> enc(s: Ser<T>, x: T) = s.enc(x)
fun <T> en2(s: Ser<T>, x: List<T>) = s.enc(x[0])
fun a(f: Fld<*>) { println(enc(f.ser, f.def())); println(enc(f.ser, f.x())); println(en2(f.ser, f.mk())); println(f.ser.let { s -> enc(f.ser, f.def()) }) }
fun main() { a(Fld(object : Ser<Int> { override fun enc(x: Int) = "i$x" }, { 4 }, { it }, { listOf(5) }, 6)) }
// CASE: a table of fields with a serializer each
import java.util.*
import java.util.function.*
class Box<T>(var v: T) { fun <R> map(f: (T) -> R): Box<R> = Box(f(v)); fun eat(f: (T) -> Unit) { f(v) } ; fun zip(o: Box<T>, f: (T, T) -> T) { v = f(v, o.v) } }
interface Ser<T> { fun enc(x: T): String; fun dec(s: String): T }
class Fld<T>(val ser: Ser<T>, var value: T, val def: () -> T)
fun <T> enc(s: Ser<T>, x: T) = s.enc(x)
fun <T> round(f: Fld<T>, g: (T) -> T) { f.value = g(f.value) }
fun <T> load(f: Fld<T>, s: String) { f.value = f.ser.dec(s) }
fun <T, R> with2(x: T, f: T.() -> R): R = x.f()
val fs: List<Fld<*>> = listOf(Fld(object : Ser<Int> { override fun enc(x: Int) = "i$x"; override fun dec(s: String) = s.toInt() }, 3) { 4 })
fun a() { fs.forEach { println(enc(it.ser, it.value)) }; fs.forEach { load(it, "7") } }
fun b() { for (f in fs) { println(f.ser.let { s -> "x" }); println(enc(f.ser, f.def())); with2(f) { println(enc(ser, value)) } } }
fun c() { println(fs.map { enc(it.ser, it.value) }.joinToString { it }); println(fs.sumOf { enc(it.ser, it.value).length }) }
fun d(b: Box<*>) { b.map { it }.map { it }.eat { println(it) }; println(b.map { listOf(it) }.v.size) }
fun e(m: Map<String, List<*>>) { println(m.mapValues { (_, l) -> l.map { it.toString() } }); println(m.values.flatMap { it }.size); println(m.entries.sortedBy { it.value.size }.map { it.key }) }
fun f(l: List<Box<out Number>>) { println(l.map { it.v.toInt() }.sum()); println(l.maxByOrNull { it.v.toDouble() }?.v); println(l.groupBy { it.v }.keys) }
fun g(c: Comparator<in String>) { println(listOf("b", "a").sortedWith(c)); println(listOf("b", "a").sortedWith { x, y -> c.compare(y, x) }); println(listOf("b", "a").maxOfWith(c) { it }) }
fun h(o: Optional<*>) { println(o.map { it.toString() }.orElse("n")); o.ifPresent { println(it) }; println(o.filter { it != null }.isPresent) }
fun i(s: java.util.stream.Stream<*>) { println(s.map { it.hashCode() }.reduce(0) { a, b -> a + b }) }
fun main() { a(); b(); c(); d(Box(5)); e(mapOf("a" to listOf(1, 2), "b" to listOf("c"))); f(listOf(Box(1), Box(2.5))); g(compareBy { it }); h(Optional.of("o")); i(listOf(1, 2).stream()) }
// CASE: reads with a smart cast and of a variable
interface Ser<T> { fun enc(x: T): String }
class Box<T>(var v: T) { fun get() = v }
class S<T>(val v: T, val box: Box<T>, val w: Box<T>, val ser: Ser<T>, val ml: MutableList<T>, val l: List<T>)
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> enc(s: Ser<U>, x: U) = s.enc(x)
fun <U, R> wit(b: Box<U>, f: (Box<U>) -> R): R = f(b)
fun <T, R> use(l: MutableList<T>, f: (MutableList<T>) -> R) = f(l)
fun a(s: S<*>) { if (s.v != null) println(enc(s.ser, s.v)) }
fun b(s: S<*>) { if (s.v is Int) give(s.box) { s.v } }
fun c(s: S<*>) { s.v ?: return; give(s.box) { s.v } }
fun d(s: S<*>) { when (s.v) { is Int -> give(s.box) { s.v }; null -> give(s.w) { s.v }; else -> println(enc(s.ser, s.v)) } }
fun e(s: S<*>) { wit(s.box) { b -> give(b) { s.v } }; use(s.ml) { it.addAll(s.l) }; use(s.ml) { it.add(s.v) } }
fun f(s: S<*>) { with(s) { give(box) { v } } }
fun g(s: S<out Number>) { if (s.v is Int) { give(s.box) { s.v }; println(s.v + 1) }; wit(s.box) { b -> give(b) { s.v } } }
fun h(a: S<*>) { var s = a; println(enc(s.ser, s.v)); s = a; println(enc(s.ser, s.v)); give(s.box) { s.v } }
fun i(a: S<*>) { var s = a; s = a; run { give(s.box) { s.v } } }
fun j(l: List<S<*>>) { var s = l[0]; for (x in l) { s = x; println(enc(s.ser, s.v)) } }
fun main() {
    fun s() = S(1, Box(2), Box(3), object : Ser<Int> { override fun enc(x: Int) = "i$x" }, mutableListOf(4), listOf(5))
    val s = s(); a(s); b(s); println(s.box.v); c(s); d(s); e(s); println(s.ml); f(s); println(s.ml); g(s); h(s); i(s); j(listOf(s, s())); println(s.box.v)
}
// CASE: values with a smart cast in a lambda that takes a captured type
class Box<T>(var v: T) { fun set(x: T) { v = x } }
class S<T>(val v: T, val box: Box<T>, val ml: MutableList<T>, val l: List<T>)
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> latl(b: MutableList<U>, f: (MutableList<U>) -> Unit) { f(b) }
inline fun <U> now(b: Box<U>, f: (Box<U>) -> Unit) { f(b) }
fun a(s: S<*>) { if (s.l is ArrayList<*>) latl(s.ml) { x -> x.addAll(s.l) } }
fun b(s: S<*>) { if (s.l is ArrayList<*>) latl(s.ml) { it.addAll(0, s.l) } }
fun c(s: S<*>) { if (s.v is Int) now(s.box) { x -> give(x) { s.v }; x.set(s.v) } }
fun d(s: S<*>) { if (s.v is Int) now(s.box) { x -> println(s.v + 1); if (s.v is Comparable<*>) give(x) { s.v } } }
fun e(s: S<*>) { val r = s; now(r.box) { x -> give(x) { r.v } } }
fun f(b: Box<in Long>, c: Boolean) { give(b) { 1 }; give(b) { if (c) 1 else 2L }; give(b) { 1 + 2 }; give(b) { -1 }; give(b) { if (c) return@give 1; 2 } }
fun main() { val s = S(1, Box(2), mutableListOf(1), arrayListOf(2)); a(s); b(s); c(s); println(s.box.v); d(s); e(s); println(s.ml); val l = Box<Any?>(null); f(l, true); println(l.v is Long) }
// CASE: literals for an in projection
class Box<T>(var v: T)
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> put(b: Box<U>, x: U) { b.v = x }
fun <T> id(x: T) = x
fun a(b: Box<in Long>, c: Boolean) { give(b) { 1 }; println(b.v is Long); put(b, 2); println(b.v is Long); give(b) { id(1) }; println(b.v is Long); give(b) { run { 1 } }; println(b.v is Long); give(b) { if (c) id(1) else 2 }; println(b.v is Long) }
fun b(b: Box<in UByte>) { give(b) { 1u }; println(b.v is UByte); put(b, 1u); println(b.v is UByte) }
fun c(b: Box<in Number>) { give(b) { 1 }; println(b.v is Int); give(b) { 1.0 }; put(b, 1L); println(b.v is Long) }
fun d(b: Box<in Comparable<Int>>) { give(b) { 1 }; println(b.v is Int) }
fun e(b: Box<in ULong>) { give(b) { 1u }; println(b.v is ULong) }
fun f(b: Box<in Byte>) { give(b) { 1 }; println(b.v is Byte) }
fun main() { a(Box<Any?>(null), true); b(Box<Any?>(null)); c(Box<Any?>(null)); d(Box<Any?>(null)); e(Box<Any?>(null)); f(Box<Any?>(null)) }
// CASE: a variable that the call before assigns
class Ser<T> { fun enc(x: T) = "<$x>" }
class F<T>(val ser: Ser<T>, val v: T, val box: Box<T>)
class Box<T>(var v: T)
fun <T> encode(s: Ser<T>, x: T) = s.enc(x)
fun <U> give(b: Box<U>, f: () -> U): Box<U> { b.v = f(); return b }
fun <T> id(x: T) = x
fun a(l: List<F<*>>) { var c = l[0]; println(l.map { c = it; encode(c.ser, c.v) }) }
fun c(l: List<F<*>>) { var c = l[0]; println(l.map { val r = encode(c.ser, c.v); c = it; r }) }
fun d(l: List<F<*>>) { var c = l[0]; println(l.map { c = it; id(encode(c.ser, c.v)) }) }
fun f(l: List<F<*>>) { var c = l[0]; println(l.map { c = it; give(c.box, c::v).v }) }
fun g(l: List<F<*>>) { var c = l[0]; println(id(run { c = l[1]; encode(c.ser, c.v) })) }
fun main() { val l = listOf(F(Ser<Int>(), 1, Box(2)), F(Ser<String>(), "a", Box("b"))); a(l); c(l); d(l); f(l); g(l) }
// CASE: calls that wait for the captured type around them
class Box<T>(var v: T)
class S<T>(val v: T, val box: Box<T>) {
    fun <R> run2(g: (T) -> R) = g(v)
    fun <R> run5(g: (T) -> R): R = g(v)
}
fun <U> give(b: Box<U>, f: () -> U) { b.v = f() }
fun <U> read(b: Box<U>, f: () -> U): U = b.v
fun <U> pick(a: U, f: () -> U): List<U> = listOf(a, f())
fun a(s: Box<String>, p: S<*>) = give(s) { p.run2 { "a" + it } }
fun b(s: Box<Any?>, p: S<*>) = give(s) { p.run2 { it } }
fun c(s: Box<in String>, p: S<*>) = give(s) { p.run5 { "c" + it } }
fun d(p: S<out CharSequence>) = pick(1) { p.run2 { it.length } }
fun e(p: S<*>) = pick("e") { p.run5 { x -> pick(x) { p.run2 { 2 } } } }
fun f(p: S<out Number>) = buildList { add(p.run2 { it.toInt() }); addAll(pick(7) { p.run5 { it.toInt() } }) }
fun g(p: S<*>) = p.run2 { x -> p.run2 { y -> x == y } }
fun main() {
    val s = S("text", Box("text"))
    val strings = Box("")
    a(strings, s); println(strings.v)
    val any = Box<Any?>(1)
    b(any, s); println(any.v)
    c(any, s); println(any.v)
    println(d(s)); println(e(s)); println(f(S(2.5, Box(2.5)))); println(g(s))
}
