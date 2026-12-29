// FILE: Maker.java
public interface Maker<T> { T make(int x); default T twice() { make(0); return make(1); } }
// FILE: Runs.java
public class Runs {
    public static <T> T run(Maker<T> maker) { return maker.twice(); }
    public static Object plain(Maker maker) { return maker.make(2); }
    public static void none(Runnable runnable) { runnable.run(); }
}
// CASE: Unit that a lambda gives to Java
// FILE: Main.kt
import java.util.concurrent.*
import java.util.function.*
fun show(c: Callable<Unit>) = println(c.call())
fun printed(x: Int) { println("printed $x") }
fun main() {
    show { println("a") }
    show(Callable { println("b") })
    println(Callable<Unit> { println("c") }.call())
    println(Callable<Unit> { }.call())
    println(Callable<Unit> { Unit }.call())
    println(Callable { println("d") }.call())
    println(Supplier<Unit> { val x = 1 }.get())
    println(java.util.function.Function<Int, Unit> { println(it) }.apply(1))
    println(BiFunction<Int, Int, Unit> { a, b -> if (a < b) return@BiFunction; println("more") }.apply(1, 2))
    println(Callable<Unit?> { null }.call())
    println(Callable<Unit?> { println("n") }.call())
    println(Callable<Any?> { println("e") }.call())
    println(Callable<Any?> { null }.call())
    println(CompletableFuture.supplyAsync { println("f") }.get())
    val c: Callable<Unit> = Callable { return@Callable }
    println(c.call())
    println(Callable(fun() { println("g") }).call())
    println(Callable(fun(): Unit { return println("h") }).call())
    println(Maker(::printed).make(3))
    println(Maker<Unit>(::printed).make(4))
    println(Runs.run { println("run $it") })
    println(Runs.run(::printed))
    println(Runs.run<Unit> { })
    println(Runs.plain { println("plain $it") })
    println(Runs.plain { })
    Runs.none { println("none") }
}
// CASE: Unit in maps of Java
// FILE: Main.kt
import java.util.concurrent.ConcurrentHashMap
fun main() {
    val m = java.util.WeakHashMap<String, Unit>()
    println(m.computeIfAbsent("a") { })
    println(m.merge("a", Unit) { p, q -> p })
    println(m.compute("a") { k, v -> println("$k $v") })
    println(m)
    val h = hashMapOf<String, Unit>()
    println(h.computeIfAbsent("a") { println(it) })
    println(h.merge("a", Unit) { p, q -> println("$p $q") })
    println(h.computeIfPresent("a") { _, _ -> })
    println(h.computeIfPresent("a") { _, _ -> null })
    println(h)
    val c = ConcurrentHashMap<Int, Unit>()
    println(c.computeIfAbsent(1) { println(it) })
    println(c)
}
// CASE: Unit that a lambda gives to functional interfaces of Kotlin
// FILE: Main.kt
fun interface Make<T> { fun make(x: Int): T }
fun interface Plain { fun make(): Unit }
fun interface Both<A, B> { fun both(a: A): B; fun twice(a: A): B { both(a); return both(a) } }
fun <T> of(m: Make<T>): T = m.make(1)
inline fun <T> inlined(crossinline f: (Int) -> T) = Make { f(it) }
fun printed(x: Int) { println("printed $x") }
fun main() {
    val m = Make { println(it) }
    println(m.make(1))
    println(of { println(it) })
    println(of<Unit> { })
    println(of(::printed))
    println(of<Any?> { println(it) })
    println(Plain { println("plain") }.make())
    println(Both<Int, Unit> { println(it) }.twice(2))
    println(inlined { println(it) }.make(3))
    val any: Make<*> = m
    println(any.make(4))
}
// CASE: Unit that a lambda gives to an interface which others extend
// FILE: Main.kt
fun interface G<T> { fun g(): T; fun twice(): T { g(); return g() } }
fun interface GU : G<Unit>
fun any(g: G<*>) { println(g.g()); println(g.twice()) }
fun main() {
    any(GU { println("a") })
    any(G<Unit> { println("b") })
    any(GU { })
    val g = GU { println("c") }
    println(g.g())
}
// CASE: Unit that a lambda gives to an interface with DefaultImpls
// OPTIONS: -jvm-default=disable
// FILE: Main.kt
fun interface G<T> { fun g(): T; fun twice(): T { g(); return g() } }
fun interface GU : G<Unit>
fun any(g: G<*>) { println(g.g()); println(g.twice()) }
fun main() {
    any(GU { println("a") })
    any(G<Unit> { println("b") })
    any(GU { })
}
// CASE: Unit that a reference to a property gives
// FILE: Main.kt
import kotlin.reflect.*
class C { val q: Unit get() = println("q"); var v: Unit = Unit }
class D<T>(val t: T)
val w: Unit get() = println("w")
val String.e: Unit get() = println("e $this")
fun <T, R> List<T>.mine(f: (T) -> R) = map { f(it) }
fun main() {
    val r: KProperty1<C, *> = C::q
    println(r.get(C()))
    val top: KProperty0<*> = ::w
    println(top.get())
    println(top())
    val bound: KProperty0<*> = C()::q
    println(bound.get())
    println((::w).get())
    println(listOf(C()).mine(C::q))
    println(listOf("a").mine(String::e))
    println(listOf(D(Unit)).mine(D<Unit>::t))
    val m: KMutableProperty1<C, Unit> = C::v
    m.set(C(), Unit)
    println(m.get(C()))
    println(java.util.concurrent.Callable(::w).call())
}

// CASE: null for the Unit? of a type argument
// FILE: Main.kt
import java.util.function.BiFunction
import java.util.function.Supplier

fun interface Make<T> { fun make(): T }
fun interface MakeOrNull<T> { fun make(): T? }
open class Holder<T>(var kept: Make<T?>) {
    var last: T? = null
    var next: () -> T? = { null }
    fun take(f: Make<T?>) = f.make()
    fun takeOrNull(f: MakeOrNull<T>) = f.make()
    fun run(f: () -> T?) = f()
    fun supply(f: Supplier<out T?>) = f.get()
    fun all(f: List<Make<T?>>) = f.map { it.make() }
    fun again() = kept
}
class UnitHolder : Holder<Unit>({ Unit }) {
    fun change() {
        kept = Make { null }
        next = { null }
        last = kept.make()
        println(last)
        last = null
        last = next()
        println(last)
        last = Unit
        println(last)
    }
}
fun <T> beside(t: T, f: Make<T?>) = f.make()
fun <T> list(vararg f: MakeOrNull<T>) = f.map { it.make() }

fun main() {
    val h = Holder<Unit> { null }
    println(h.take { null })
    println(h.takeOrNull { null })
    println(h.run { null })
    println(h.supply { null })
    println(h.take { })
    println(h.take(h.kept))
    println(h.take(h.again()))
    println(h.all(listOf(h.kept, Make { Unit })))
    println(beside(Unit) { null })
    println(list<Unit>({ null }, { }))
    println(MakeOrNull<Unit> { null }.make())
    println(Supplier<Unit> { null }.get())
    h.kept = Make { }
    println(h.kept.make())
    h.kept = Make { null }
    println(h.kept.make())
    h.next = { null }
    println(h.run(h.next))
    println(h.next())
    println(h?.next())
    println(with(h) { next() })
    println(listOf(h).map { it.next() })
    h.last = null
    println(h.last)
    UnitHolder().change()
    val m = hashMapOf("a" to Unit)
    val drop = BiFunction<String, Unit, Unit?> { _, _ -> null }
    println(m.computeIfPresent("a", drop))
    println(m)
}
