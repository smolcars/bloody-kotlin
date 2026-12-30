// CASE: declarations whose types come from the values of projections
// FILE: lib/Lib.kt
package lib
import java.util.Optional
import java.util.concurrent.CompletableFuture
class Inv<E>(val e: E) {
    fun <R> map(f: (E) -> R): Inv<R> = Inv(f(e))
    fun <R> of(f: (Inv<E>) -> R): R = f(this)
    fun <R> list(f: (List<E>) -> R): R = f(listOf(e))
}
fun <T> inv(t: T): Inv<T> = Inv(t)
fun f1(o: Optional<*>) = o.map { it }
fun f2(c: CompletableFuture<out CharSequence>) = c.thenApply { it }
fun f3(o: Optional<*>) = o.map { listOf(it) }
fun f4(o: Optional<out CharSequence>) = o.map { it to 1 }
fun f5(s: java.util.stream.Stream<*>) = s.map { x -> { x } }
fun f6(o: Optional<in String>) = o.map { inv(it) }
fun f7(v: Inv<out CharSequence>) = v.map { it }
fun f8(v: Inv<*>) = v.map { it }
fun f9(v: Inv<in String>) = v.map { inv(it) }
fun g1(v: Inv<out CharSequence>) = v.map { { it } }
fun g2(v: Inv<out CharSequence>) = v.of { it }
fun g3(v: Inv<*>) = v.of { it }
fun g4(v: Inv<in String>) = v.of { listOf(it) }
fun g5(v: Inv<out CharSequence>) = v.list { it }
fun <T> g6(x: Inv<out T>) = x.map { inv(it) }
fun <T : CharSequence> g7(x: Inv<out T>) = x.map { a -> class L { val b = a; fun c() = inv(a) }; L().c() }
fun g8(v: Inv<out Number?>) = v.map { it }
class C(x: Inv<out CharSequence>, y: Optional<*>, z: Optional<in String>) {
    val a = x.map { it }
    val b = x.map { inv(it) }
    val c = x.map { { it } }
    val d = y.map { it }
    val e = y.map { x -> { x } }
    val f = z.map { inv(it) }
    val g by lazy { x.map { it } }
    val h = x.map { y -> y.length to y }
    val i get() = a.map { inv(it) }
}
fun inside(x: Inv<out CharSequence>): Any = x.map { y -> object { val a = y; fun b() = inv(y); fun c() = y } }.e
fun starInside(x: Inv<*>): Any = x.map { y -> object { val a = y; fun b() = inv(y); fun c() = y } }.e
fun localInside(x: Inv<out List<CharSequence>>) = x.map { y -> fun f(z: List<String>) = object { fun c() = y.size + z.size }
    f(listOf("")) as Any }.e
// FILE: Main.kt
import lib.*
import java.util.Optional
import java.util.concurrent.CompletableFuture
fun show(k: Class<*>) {
    for (m in k.declaredMethods.filter { !it.isSynthetic && "lambda" !in it.name }.sortedBy { it.name }) println(m.name + ": " + m.genericReturnType)
    for (m in k.declaredFields.sortedBy { it.name }) println(m.name + ": " + m.genericType)
}
fun main() {
    show(Class.forName("lib.LibKt")); show(C::class.java); show(inside(Inv("abc")).javaClass); show(starInside(Inv(1)).javaClass); show(localInside(Inv(listOf("a"))).javaClass)
    val o: Optional<Any> = f1(Optional.of("f1")); println(o.get())
    val c: CharSequence = f2(CompletableFuture.completedFuture("f2")).get(); println(c)
    val l: List<Any> = f3(Optional.of("f3")).get(); println(l)
    println(f4(Optional.of("f4")).get().first.length); println(f6(Optional.of("f6")).get().e)
    val v: Inv<CharSequence> = f7(Inv("f7")); println(v.e.length)
    val w: Inv<Any?> = f8(Inv(null)); println(w.e)
    println(f9(Inv("f9")).e.e); println(g1(Inv("g1")).e().length); println(g2(Inv("g2")).e.length); println(g3(Inv(3)).e); println(g4(Inv("g4"))[0].e)
    println(g5(Inv("g5"))[0].length); println(g6(Inv("g6")).e.e.length); println(g7(Inv("g7")).e.e.length)
    val n: Inv<Number?> = g8(Inv(8)); println(n.e)
    val d = C(Inv("abc"), Optional.of(1), Optional.of("z"))
    println(d.a.e.length); println(d.b.e.e.length); println(d.c.e().length); println(d.d.get()); println(d.f.get().e); println(d.g.e.length); println(d.h.e.second.length); println(d.i.e.e.length)
}
// CASE: equal calls on a projection
import java.util.Optional
class Inv<E>(val e: E) { fun <R> map(f: (E) -> R): Inv<R> = Inv(f(e)) }
fun a(o: Optional<out CharSequence>) { var s = o.map { it }; s = o.map { it }; println(s.get().length) }
fun b(o: Optional<*>) { var s = o.map { it }; s = o.map { it }; println(s.get()) }
fun c(o: Inv<out CharSequence>) { var s = o.map { it }; s = o.map { it }; println(s.e.length) }
fun d(o: Optional<out CharSequence>, b: Boolean) {
    val s = if (b) o.map { it } else o.map { it }
    val l = listOf(o.map { it }, o.map { it })
    println(s.get().length + l.size + l[0].get().length)
    val x: Optional<out CharSequence> = o.map { it }; println(x)
}
fun main() { a(Optional.of("a")); b(Optional.of("b")); c(Inv("c")); d(Optional.of("d"), true); d(Optional.of("d"), false) }
// CASE: captured values where one is expected
class Inv<E>(val e: E) { fun foo(f: (E) -> E): E = f(e); fun self(f: (Inv<E>) -> Inv<E>): Inv<E> = f(this) }
fun <T> id(t: T): T = t
fun a(x: Inv<out CharSequence>) = x.foo { id(it) }
fun b(x: Inv<out CharSequence>) = x.foo { it.also { y -> println(y.length) } }
fun c(x: Inv<out CharSequence>) = x.foo { run { it } }
fun d(x: Inv<out CharSequence>) = x.foo { if (it.length > 1) it else id(it) }
fun e(x: Inv<out CharSequence>) = x.foo { it.takeIf { y -> y.length > 1 } ?: it }
fun f(x: Inv<out CharSequence>) = x.foo { it.apply { println(length) } }
fun g(x: Inv<out CharSequence>) = x.foo { a -> var o = a; o = a; o }
fun h(x: Inv<out CharSequence>) = x.self { it }
fun main() { val x = Inv("abc"); println(a(x)); println(b(x)); println(c(x)); println(d(x)); println(e(x)); println(f(x)); println(g(x)); println(h(x).e) }
// CASE: values that are no captures any more
// NAMES:
// OTHER COLUMNS: Main.kt:15:51 Main.kt:16:55 Main.kt:17:56 Main.kt:21:80
class Inv<E>(val e: E) {
    fun foo(f: (E) -> E) = f(e)
    fun <R> map(f: (E) -> R): Inv<R> = Inv(f(e))
    fun self(f: (Inv<E>) -> Inv<E>): Inv<E> = f(this)
}
fun <T> id(t: T): T = t
fun <T> inv(t: T): Inv<T> = Inv(t)
fun b(x: Inv<out CharSequence>) = x.foo { val y = id(it); y }
fun c(x: Inv<out CharSequence>) = x.foo { val y = it; y }
fun d(x: Inv<out CharSequence>) = x.foo { val l = listOf(it); l[0] }
fun e(x: Inv<out CharSequence>) = x.foo { it.let { it } }
fun g(x: Inv<out CharSequence>) = x.foo { val (a) = listOf(it); a }
fun j(x: Inv<out CharSequence>) = x.foo { it.run { this } }
fun k(x: Inv<out CharSequence>) = x.foo { with(it) { this } }
fun m(x: Inv<out CharSequence>) = x.foo { inv(it).e }
fun n(x: Inv<out CharSequence>) = x.foo { inv(it).foo { it } }
fun o(x: Inv<out CharSequence>) = x.foo { x.map { it }.e }
fun p(x: Inv<out CharSequence>) = x.foo { listOf(it).first() }
fun t(x: Inv<out CharSequence>) = x.foo { a -> fun u() = a
    u() }
fun u(x: Inv<out CharSequence>) = x.foo { a -> val o = object { val q = a }; o.q }
fun v(x: Inv<out CharSequence>) = x.foo { a -> var o = a; o }
fun w(x: Inv<out CharSequence>) = x.self { val y = it; y }
fun main() {}
// CASE: calls that give what a lambda got from a projection
class Inv<E>(val e: E) { fun foo(f: (E) -> E): E = f(e); fun bar(f: (E) -> E, i: Int): E = f(e) }
fun <T> id(t: T): T = t
fun <T> T.self(): T = this
fun <T> two(t: T, u: T): T = t
fun <T> gen(f: () -> T): T = f()
fun a(x: Inv<out CharSequence>) = x.foo { id(it) }
fun b(x: Inv<out CharSequence>) = x.foo { it.self() }
fun c(x: Inv<out CharSequence>) = x.foo { two(it, it) }
fun d(x: Inv<out CharSequence>) = x.foo { return@foo id(it) }
fun e(x: Inv<out CharSequence>) = x.foo { gen { it } }
fun i(x: Inv<out CharSequence>) = x.foo { y -> id(y) }
fun j(x: Inv<out CharSequence>) = x.foo { if (it.length > 1) id(it) else it }
fun k(x: Inv<out CharSequence>) = x.foo { (id(it)) }
fun main() { val x = Inv("abc"); println(a(x)); println(b(x)); println(c(x)); println(d(x)); println(e(x)); println(i(x)); println(j(x)); println(k(x)) }
// CASE: a literal in a branch beside a value with a star
class Box<T>(val t: T)
fun <T> maybe(t: T): T? = t
fun <T, V> second(b: Box<T>, v: V): V = v
fun f(box: Box<*>, on: Boolean) { val r = second(box, if (on) maybe(1) ?: 2 else 3L); println(r); println((r as Any).javaClass) }
fun main() { f(Box(1), true); f(Box(1), false) }
// CASE: values of a star whose parameter keeps null out or has other bounds than the function
import java.util.concurrent.atomic.AtomicReference
fun <T> value(r: AtomicReference<T>): T = r.get()
fun <T> values(r: AtomicReference<T>): List<T> = listOf(r.get())
class Box<T>(val t: T)
fun <T> boxed(r: AtomicReference<T>): Box<T> = Box(r.get())
fun java(r: AtomicReference<*>) {
    val a: Any = value(r); println(a)
    val b: List<Any> = values(r); println(b)
    val c: Any = boxed(r).t; println(c)
    val d: Box<out Any> = boxed(r); println(d.t)
    println(value(r).hashCode() == a.hashCode())
}
interface Element { fun name() = "element" }
interface Owner<E> where E : Owner<E>, E : Element
interface Variable<F : Variable<F>> : Element, Owner<F> { fun type() = "type" }
interface Symbol<E> where E : Owner<E>, E : Element { val owner: E }
interface VariableSymbol<D : Variable<D>> : Symbol<D>
fun <D> Symbol<D>.phased(): D where D : Element, D : Owner<D> = owner
fun <T> T.give(f: (T) -> Unit) = f(this)
class Local : Variable<Local>
class LocalSymbol(override val owner: Local) : VariableSymbol<Local>
fun bounds(s: Symbol<*>, v: VariableSymbol<*>) {
    v.phased().give { println(it.name() + it.type()) }
    val x = v.phased(); println(x.type())
    if (s !is VariableSymbol) return
    s.phased().give { println(it.type()) }
}
fun main() { java(AtomicReference("a")); bounds(LocalSymbol(Local()), LocalSymbol(Local())) }
