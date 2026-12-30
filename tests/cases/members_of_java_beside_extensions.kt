// Members that Kotlin's collections have from Java, beside extensions of the same name. Only an extension with @HidesMembers, as the standard library's forEach, comes before them, and only if it takes the arguments.
// CASE: a reference with a key and a value, on a Map
fun put(key: String, value: Any) { println("$key=$value") }
fun main() { val data: Map<String, Any> = mapOf("a" to 1); data.forEach(::put) }
// CASE: a bound reference to a method of Kotlin
class Sink { fun put(key: String, value: Int) { println("sink $key=$value") } }
fun main() { val sink = Sink(); val data = mapOf("a" to 1); data.forEach(sink::put) }
// CASE: a bound reference to a method of Java
fun main() { val tree = java.util.TreeMap<String, Int>(); val data = mapOf("b" to 1, "a" to 2); data.forEach(tree::put); println(tree) }
// CASE: a bound reference with an overload of three parameters
class Sink { fun put(key: String, value: Int) { println("two $key=$value") }; fun put(key: String, value: Int, n: Int) { println("three") } }
fun main() { val sink = Sink(); val data = mapOf("a" to 1); data.forEach(sink::put) }
// CASE: on a HashMap and on others
class Sink { fun put(key: String, value: Int) { println("sink $key=$value") } }
fun put(key: String, value: Int) { println("top $key=$value") }
fun main() { val sink = Sink(); val data = HashMap<String, Int>(); data["a"] = 1; data.forEach(sink::put); data.forEach(::put); val m: MutableMap<String, Int> = data; m.forEach(::put); java.util.TreeMap(data).forEach(::put) }
// CASE: the calls that need no conversion of a reference, and an own class of the same shape
import java.util.concurrent.ConcurrentHashMap
import java.util.function.BiConsumer
class Sink { fun put(key: String, value: Int) { println("sink $key=$value") } }
fun put(key: String, value: Int) { println("top $key=$value") }
fun show(e: Map.Entry<String, Int>) { println("entry ${e.key}") }
class Own { fun each(f: BiConsumer<String, Int>) { print("member "); f.accept("k", 1) } }
fun Own.each(f: (String) -> Unit) { print("extension "); f("x") }
fun one(x: String) { println("one $x") }
fun main() { val sink = Sink(); val data = mapOf("a" to 1); data.forEach { k, v -> println("lambda $k$v") }; data.forEach { e -> println("entry $e") }; data.forEach { (k, v) -> println("$k $v") }
    data.forEach(BiConsumer(sink::put)); data.forEach(::show)
    val c = ConcurrentHashMap<String, Int>(); c["z"] = 3; c.forEach(1L, ::put); c.forEach(::put); c.forEach(::show)
    Own().each(::put); Own().each(::one) }
// CASE: references to functions with defaults, generic, returning, local and extension functions
fun interface Two { fun go(a: String, b: Int) }
fun pair(a: String, b: Int = 9, c: Int = 5) { println("$a$b$c") }
fun entry(e: Any, b: Int = 4) { println("$e$b") }
fun <K, V> gen(a: K, b: V) { println("$a $b") }
fun ret(a: String, b: Int) = "r".also { println("ret $a$b") }
fun nul(a: String?, b: Any?) { println("nul $a$b") }
fun Map<String, Int>.ext(a: String, b: Int) { println("ext $size $a$b") }
class C { val seen = mutableListOf<String>(); fun own(a: String, b: Int) { seen += "$a$b" }
    fun a(m: Map<String, Int>) { m.forEach(::own); m.forEach(this::own); println(seen) }
    fun b(m: Map<String, Int>) = with(m) { forEach(::own); println(seen) } }
class M : HashMap<String, Int>() { fun f(a: String, b: Int) { println("in $a$b") }; fun a() { forEach(::f); this.forEach(::f) } }
fun main() { val m = mapOf("a" to 1)
    m.forEach(::pair); m.forEach(::entry); m.forEach(::gen); m.forEach(::ret); m.forEach(::nul); m.forEach(m::ext)
    C().a(m); C().b(m); val x = M(); x["q"] = 1; x.a()
    val n: Map<String, Int>? = m; n?.forEach(::ret)
    val v: (String, Int) -> Unit = { a, b -> println("val $a$b") }; m.forEach(v)
    fun loc(a: String, b: Int) { println("loc $a$b") }; m.forEach(::loc); m.forEach(fun(a: String, b: Int) { println("anon $a$b") }) }
// CASE: maps with projections, of enums and of the system
fun <K, V> all(m: Map<K, V>, sink: MutableMap<K, V>) { m.forEach(sink::put) }
fun star(m: Map<*, *>) { m.forEach(::any) }
fun any(a: Any?, b: Any?) { println("$a-$b") }
fun out(m: Map<out CharSequence, Number>) { m.forEach(::any); m.forEach(::cs) }
fun cs(a: CharSequence, b: Number) { println("cs $a$b") }
fun main() { val s = mutableMapOf<String, Int>(); all(mapOf("a" to 1), s); println(s); star(s); out(s)
    val e = java.util.EnumMap<Thread.State, Int>(Thread.State::class.java); e[Thread.State.NEW] = 1; e.forEach(::any)
    val p = java.util.Properties(); p["k"] = "v"; p.forEach(::any); System.getenv().filterKeys { it == "HOME" }.forEach(::any)
    val sb = StringBuilder(); mapOf("a" to "b").forEach(System::setProperty); println(System.getProperty("a")) }
// CASE: references that both take, adapted ones and calls around
fun amb(a: String, b: Int) { println("two $a$b") }
fun amb(e: Map.Entry<String, Int>) { println("entry $e") }
fun all(vararg x: Any?) { println("all ${x.size}") }
fun dflt(e: Map.Entry<String, Int>, b: Int = 4) { println("dflt $b") }
fun dfl2(a: String, b: Int, c: Int = 3) { println("dfl2 $a$b$c") }
fun <T> gen1(a: T) { println("gen1 $a") }
fun <T> genb(a: T) { println("genb1 $a") }
fun <T> genb(a: T, b: T) { println("genb2 $a") }
class S { fun p(a: String, b: Int) { println("m $a$b") } }
fun S.p(e: Map.Entry<String, Int>) { println("ext $e") }
fun id(x: Unit) = x
fun <T> same(x: T) = x
fun main() { val m = mapOf("a" to 1); m.forEach(::amb); HashMap(m).forEach(::amb); m.forEach(::all); m.forEach(::dflt); m.forEach(::dfl2); m.forEach(::gen1); m.forEach(::genb); m.forEach(S()::p)
    println(m.forEach(::dfl2)); id(m.forEach(S()::p)); same(m.forEach(::dfl2)); val r = m.forEach(::dfl2); println(r); m.forEach({ k, v -> println(k + v) }); m.apply { forEach(::dfl2) }.forEach(::dflt); (m as Map<String, Int>?)?.forEach(::dfl2) }
// CASE: references in lambdas, scopes, initializers and conditions
class Sink { fun put(k: String, v: Int) { println("$k$v") } }
class A(val data: Map<String, Int>, val sink: Sink) { fun a() { data.forEach(sink::put); data.forEach(this.sink::put); sink.apply { data.forEach(::put) }; sink.run { data.forEach(this::put) }
    if (data.isNotEmpty()) data.forEach(sink::put) else data.forEach(::q); listOf(data).forEach { it.forEach(sink::put) }; listOf(data).forEach { d -> d.forEach { k, v -> d.forEach(::q) } }
    data.toList().forEach(::pr); val f = { data.forEach(sink::put) }; f(); object { init { data.forEach(::q) } } }
    private fun q(k: String, v: Int) { println("q$k$v") }; private fun pr(p: Pair<String, Int>) { println(p) }; companion object { fun s(k: String, v: Int) { println("s$k$v") } }; fun b() { data.forEach(::s); data.forEach(Companion::s) } }
fun main() { val a = A(mapOf("a" to 1), Sink()); a.a(); a.b() }
// CASE: references to the map that is built
fun put2(a: String, b: Int) { println("put2 $a$b") }
fun main() { val m = mapOf("a" to 1, "b" to 2)
  println(buildMap<String, Int> { m.forEach(::put) }); println(buildMap { m.forEach(::put) }); println(buildMap { put("q", 1); m.forEach(this::put) })
  println(buildMap { put("q", 1); forEach(::put2); m.forEach { k, v -> put(k, v) } }); val t = HashMap<String, Any>(); m.forEach(t::put); println(t); m.forEach(t::putIfAbsent); m.forEach(mutableMapOf<String, Int>()::set); println(HashMap<String, Int>().apply { m.forEach(::put) }); println(mutableMapOf<String, Int>().also { m.forEach(it::put) }) }
// CASE: classes that implement the interfaces, type parameters and smart casts
class Node(val n: Int) : Iterable<Node> { override fun iterator() = listOf<Node>().iterator(); fun forEach(f: (Int) -> Unit) { println("own"); f(n) } }
class Mm(val d: Map<String, Int>) : Map<String, Int> by d
class Mo(val d: Map<String, Int>) : Map<String, Int> by d { override fun forEach(a: java.util.function.BiConsumer<in String, in Int>) { println("mine"); d.forEach(a) } }
fun put(a: String, b: Int) { println("put $a$b") }
fun sh(e: Any?) { println("sh $e") }
fun <M : Map<String, Int>> gm(m: M) { m.forEach(::put); m.forEach(::sh) }
fun main() { Node(1).forEach(::sh); Mm(mapOf("a" to 1)).forEach(::put); Mo(mapOf("a" to 1)).forEach(::put); Mo(mapOf("a" to 1)).forEach { k, v -> println(k) }; Mo(mapOf("a" to 1)).forEach { e -> println(e) }; gm(mapOf("a" to 2))
  val x: Any = mapOf("a" to 1); if (x is Map<*, *>) { x.forEach(::sh); x.forEach(::two) }; listOf(mapOf("a" to 1)).forEach { it.forEach(::put) }; sequenceOf(1).forEach(::sh); "ab".forEach(::sh); arrayOf(1).forEach(::sh); intArrayOf(3).forEach(::sh) }
fun two(a: Any?, b: Any?) { println("two $a$b") }
// CASE: values of function types and objects of functional interfaces
import java.util.function.*
fun one(x: Int) { println("one $x") }
fun main() { val l = listOf(1, 2); l.forEach(::one); val f: (Int) -> Unit = ::one; l.forEach(f); val c = Consumer<Int> { println("c$it") }; l.forEach(c); l.forEach(Consumer { println("d$it") }); val a: Any = c; if (a is Consumer<*>) { @Suppress("UNCHECKED_CAST") l.forEach(a as Consumer<Int>) }
  val g: Function1<Int, Unit> = f; l.forEach(g); val h = fun(x: Int) { println("h$x") }; l.forEach(h); val m = mapOf("a" to 1); val b: Function2<String, Int, Unit> = { x, y -> println(x + y) }; m.forEach(b); val n: ((String, Int) -> Unit)? = b; if (n != null) m.forEach(n)
  class F : (String, Int) -> Unit { override fun invoke(a: String, b: Int) { println("F$a$b") } }; m.forEach(F()); m.forEach(if (l.size > 1) b else n!!); m.forEach(mk()) }
fun mk(): (String, Int) -> Unit = { a, b -> println("mk$a$b") }
// CASE: own members with functional interfaces of Java
import java.util.function.BiConsumer
import java.util.function.Function as JF
class Own { fun each(f: BiConsumer<String, Int>) { print("member "); f.accept("k", 1) }; fun two(f: JF<String, Int>): String = "member " + f.apply("abc"); fun non(f: Runnable) { print("m "); f.run() } }
inline fun Own.each(f: (Map.Entry<String, Int>) -> Unit) { print("extension ") ; f(mapOf("z" to 1).entries.first()) }
fun Own.two(f: (Int) -> Int): String = "extension " + f(5)
inline fun Own.non(f: (Int) -> Unit) { print("e "); f(1) }
open class Jt<K, V>(val k: K, val v: V) { fun each(f: BiConsumer<in K, in V>) { print("member "); f.accept(k, v) } }
inline fun <K, V> Jt<out K, V>.each(f: (Map.Entry<K, V>) -> Unit) { print("extension ") }
fun put(key: String, value: Int) { println("top $key=$value") }
fun show(e: Map.Entry<String, Int>) { println("entry ${e.key}") }
fun len(s: String) = s.length
fun inc(x: Int) = x + 1
fun run0() { println("run") }
fun run1(x: Int) { println("run$x") }
fun main() { Own().each(::put); Own().each(::show); println(Own().two(::len)); println(Own().two(::inc)); Own().non(::run0); Own().non(::run1); Jt("a", 1).each(::put); Jt("a", 1).each(::show) }
// CASE: own extensions beside the members of Java, which come first
fun MutableList<Int>.removeIf(f: (Int) -> Boolean): Boolean { println("ext removeIf"); return false }
fun <K, V> MutableMap<K, V>.replaceAll(f: (K, V) -> V) { println("ext replaceAll") }
fun <K, V> MutableMap<K, V>.computeIfAbsent(k: K, f: (K) -> V): V { println("ext cia"); return f(k) }
fun MutableList<Int>.stream(): Int { println("ext stream"); return 1 }
fun Map<String, Int>.getOrDefault(k: String, d: Int): Int { println("ext god"); return d }
fun MutableList<Int>.replaceAll(f: (Int) -> String) { println("ext string") }
fun p(x: Int) = x > 1
fun up(x: Int) = x + 1
fun st(x: Int) = "s"
fun main() { val l = mutableListOf(1, 2); println(l.removeIf { it > 1 }); println(l.removeIf(::p)); val f: (Int) -> Boolean = { true }; println(l.removeIf(f)); println(l)
  val m = mutableMapOf("a" to 1); m.replaceAll { k, v -> v + 1 }; println(m); println(m.computeIfAbsent("b") { 5 }); println(m.computeIfAbsent("c", String::length)); println(l.stream().count()); println(m.getOrDefault("z", 3))
   println(l)
  val a = ArrayList<Int>(); a.add(4); println(a.removeIf { it > 1 }); println(a.stream().count()); val h = HashMap<String, Int>(); println(h.computeIfAbsent("b") { 5 }) }
// CASE: own extensions beside members of Java that Kotlin hides
fun <T> List<T>.reversed(): String = "ext reversed"
fun <T> MutableList<T>.removeFirst(): String = "ext rf"
fun <T> List<T>.getFirst(): String = "ext gf"
fun <T> MutableList<T>.addLast(x: T) { println("ext al") }
fun <T> Collection<T>.parallelStream(): String = "ext ps"
fun <K, V> Map<K, V>.getOrDefault(k: K, d: V, x: Int = 3): String = "ext god3"
fun <T> Collection<T>.toArray(): String = "ext ta"
fun MutableList<Int>.sort(c: Comparator<Int>?) { println("ext sort") }
fun Iterator<Int>.forEachRemaining(f: (Int) -> Unit) { println("ext fer") }
fun <T> Iterable<T>.spliterator(): String = "ext sp"
fun MutableIterator<Int>.remove(): String = "ext rem"
fun main() { val l = mutableListOf(1, 2); println(l.reversed()); println(l.removeFirst()); println(l.getFirst()); l.addLast(3); println(l.parallelStream().toString().take(5)); println(mapOf(1 to 2).getOrDefault(5, 6)); println(l.toArray().toString().take(6))
  l.iterator().forEachRemaining { println(it) }; println(l.spliterator().toString().take(6)); val r: List<Int> = l; println(r.reversed()); println(r.getFirst()) ; println(ArrayList(l).reversed()); println(ArrayList(l).removeFirst()) }
// CASE: an own forEach, which comes after both
fun <T> Iterable<T>.forEach(f: (T) -> Unit) { println("my list") }
fun <K, V> Map<K, V>.forEach(f: (K, V) -> Unit) { println("my map") }
fun <K, V> HashMap<K, V>.forEach(f: (Map.Entry<K, V>) -> Unit) { println("my hash") }
fun put(a: String, b: Int) { println("put") }
fun show(e: Map.Entry<String, Int>) { println("show") }
fun sh(e: Int) { println("sh") }
fun main() { val m = mapOf("a" to 1); m.forEach { k, v -> println("lam2") }; m.forEach { e -> println("lam1") }
  val h = HashMap(m); h.forEach { k, v -> println("lam2") }; h.forEach { e -> println("lam1") }; h.forEach(::put);
  listOf(1).forEach { println("l") }; listOf(1).forEach(::sh); ArrayList(listOf(1)).forEach { println("al") } }
// CASE: addSuppressed, which is an extension, and an own sort
fun MutableList<Int>.sort(c: Comparator<Int>?) { println("ext sort") }
fun main() { val e = java.io.IOException("x"); e.addSuppressed(e); println(e.suppressed.size); val f: Exception = java.lang.RuntimeException("y"); f.addSuppressed(e); println(f.suppressed.size); val g: Throwable = f; listOf(e).forEach(g::addSuppressed); println(g.suppressed.size); val l = mutableListOf(2, 1); l.sort(null); println(l); ArrayList(l).sort(null) }
// CASE: maps and methods of Java
// FILE: J.java
import java.util.*; import java.util.function.*;
public class J extends HashMap<String, Integer> { public J() { super(); put("j", 2); } public static Map<String, Integer> map() { Map<String, Integer> m = new HashMap<>(); m.put("a", 1); return m; }
 public static void st(String a, Integer b) { System.out.println("st " + a + b); } public void inst(String a, int b) { System.out.println("inst " + a + b); } public void each(BiConsumer<String, Integer> f) { f.accept("e", 1); } }
// FILE: Main.kt
fun main() { val m = J.map(); m.forEach(::put); m.forEach(J::st); m.forEach(J()::inst); J().each(::put); J().forEach(::put); J().forEach(::show); val t: java.util.AbstractMap<String, Int> = java.util.TreeMap(m); t.forEach(J()::inst); J().apply { put("z", 4) }.forEach(::put) }
fun put(a: String, b: Int) { println("put $a$b") }
fun show(e: Map.Entry<String, Int>) { println("show $e") }
// CASE: overloads of which one is more specific
fun two(a: String, b: Int) { println("SI") }
fun two(a: Any, b: Any) { println("AA") }
fun ent(e: Map.Entry<String, Int>) { println("E") }
fun ent(e: Any) { println("A") }
fun main() { val m = mapOf("a" to 1); m.forEach(::two); m.forEach(::ent) }
// CASE: members that take a function beside those that take an object
import java.util.function.BiConsumer
class O { fun each(f: BiConsumer<String, Int>) { print("bi ") }; fun each(f: (String, Int) -> Unit) { print("fn ") } }
fun O.each(f: (String) -> Unit) { print("ext ") }
class Q : HashMap<String, Int>() { fun forEach(f: (String, Int) -> Unit) { println("own fn") } }
fun put(a: String, b: Int) { }
fun one(a: String) { }
fun main() { O().each(::put); O().each(::one); println(); val q = Q(); q["a"] = 1; q.forEach(::put); q.forEach { a, b -> println("l2") }; q.forEach { e -> println("l1") } }
// CASE: an own member of a class that extends HashMap
class Q : HashMap<String, Int>() { fun forEach(f: (Map.Entry<String, Int>) -> Unit) { println("own entry") } }
fun put(a: String, b: Int) { println("put") }
fun show(a: Map.Entry<String, Int>) { println("show") }
fun main() { val q = Q(); q["a"] = 1; q.forEach(::put); q.forEach(::show); q.forEach { a, b -> println("l2") }; q.forEach { e -> println("l1") }; val r: Map<String, Int> = q; r.forEach(::put) }
// CASE: an own infix extension, which the library's is not
infix fun <T> Iterable<T>.forEach(f: (T) -> Unit) { print("own "); for (x in this) f(x) }
fun sh(x: Int) { println("sh$x") }
fun main() { listOf(1) forEach { println(it) }; listOf(1) forEach ::sh; listOf(1).forEach { println(it) } }
// CASE: an own infix member
class Own(val n: Int) : Iterable<Int> { override fun iterator() = listOf(n).iterator(); infix fun forEach(f: (Int) -> Unit) { print("own "); f(n) } }
fun main() { val o = Own(2); o forEach { println(it) }; o forEach ::println; o.forEach { println(it) } }
// CASE: an own member for lambdas that declare other types
class Node(val n: Int) : Iterable<Node> { override fun iterator() = listOf<Node>(this).iterator(); fun forEach(f: (Int) -> Unit) { print("own "); f(n) } }
fun main() { val o = Node(1); o.forEach { n: Int -> println(n) }; o.forEach(fun(n: Int) { println(n) }); o.forEach { n: Node -> println(n.n) }; o.forEach(fun(n: Node) { println(n.n) }); o.forEach { n -> println((n as Any) is Node) }; o.forEach { println((it as Any) is Node) }
  mapOf("a" to 1).forEach { k: String, v: Int -> println(k + v) }; mapOf("a" to 1).forEach { e: Map.Entry<String, Int> -> println(e) }; mapOf("a" to 1).forEach { (k, v) -> println(k + v) }; mapOf("a" to 1).forEach { e: Any -> println(e) } }
// CASE: references bound to values with lambdas and objects
class S(val ok: Boolean) { fun put(k: String, v: Int) { println("$ok$k$v") } }
fun main() { val m = mapOf("a" to 1); val l = listOf(S(false), S(true)); m.forEach(l.first { it.ok }::put); m.forEach(object { fun p(k: String, v: Int) { println("o$k$v") } }::p); m.forEach(run { val z = l.map { s -> s }; z[0] }::put)
  m.forEach(object { val q = object { override fun toString() = "in" }; fun p(k: String, v: Int) { println("$q$k$v" + { k }()) } }::p); m.forEach(l.first { x -> x.ok.let { y -> y } }.let { it }::put) }
// CASE: function values from casts, conditions and parentheses, and objects
import java.util.function.BiConsumer
fun put(k: String, v: Int) { println("p$k$v") }
fun put2(k: String, v: Int) { println("q$k$v") }
fun main() { val m = mapOf("a" to 1); val c = m.size == 1
  m.forEach(::put as (String, Int) -> Unit); m.forEach(if (c) ::put else ::put2); m.forEach(object : BiConsumer<String, Int> { override fun accept(k: String, v: Int) { println("o$k$v") } })
  m.forEach(when { c -> ::put; else -> ::put2 }); m.forEach((::put)); m.forEach(({ k: String, v: Int -> println("l$k$v") })) }
// CASE: an own member for a String, and converted objects
import java.util.function.*
class O(val n: Int) : Iterable<Int> { override fun iterator() = listOf(n).iterator(); fun forEach(f: (String) -> Unit) { f("own") } }
fun main() { val l = listOf(1, 2); O(1).forEach { x: String -> println(x) }; O(1).forEach { x: Int -> println(x) }; O(1).forEach { x: Any -> println(x) }; O(1).forEach { println(it) }
  O(1).forEach(fun(x: String) { println(x) }); l.forEach(object : Consumer<Int> { override fun accept(x: Int) { println("c$x") } })
  val m = mapOf("a" to 1); m.forEach(mapOf(1 to ::two).values.first()); m.forEach { a: String, b: Int -> println(a + b) } }
fun two(a: String, b: Int) { println("two$a$b") }
// CASE: own extensions with the annotation, which counts for two names only
@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
class A { fun foo() = "member"; fun forEach(f: (Int) -> Unit) { println("member") } }
@kotlin.internal.HidesMembers fun A.foo() = "ext"
@kotlin.internal.HidesMembers fun A.forEach(f: (Int) -> Unit) { println("ext") }
fun main() { println(A().foo()); A().forEach { }; A().forEach(::println) }
// CASE: references and lambdas for the builder's own values, before and after others
fun show(e: Any?) { println("s$e") }
fun put2(k: String, v: Int) { println("p$k$v") }
fun main() { println(buildMap { put("a", 1); forEach(::show); put("b", 2); forEach(::put2); put("c", 3); forEach(::show) }); println(buildMap { forEach(::put2); put("q", 1) })
  println(buildList { add(1); forEach(::show); add(2); forEach(::println2); add(3) }); println(buildMap { forEach(::show); put("a", 1.5) }) }
fun println2(x: Int) { println("i$x") }
// CASE: lambdas with declared types for the builder's own values
fun <K, V> MutableMap<K, V>.store(n: Int) { println("n") }
fun main() { println(buildMap { forEach { k: String, v: Int -> println(k + v) }; put("a", 1); forEach { k: String, v: Int -> println(k + v) } })
  println(buildList { forEach { x: String -> println(x) }; add("z") }) }
// CASE: generic overloads that do not take an entry
fun <T> g(e: List<T>) { println("l") }
fun <T : Comparable<T>> h(e: T) { println("c") }
fun h(k: String, v: Int) { println("kv") }
fun g(k: String, v: Int) { println("kv") }
fun <T> r(e: T): T = e
fun r(k: String, v: Int) { println("kvr") }
fun main() { val m = mapOf("a" to 1); m.forEach(::g); m.forEach(::h); m.forEach(::r) }
// CASE: a private overload that takes an entry
fun String.g(e: Any) = 1
class A { private fun g(e: Any) { }; fun g(k: String, v: Int) { println("kv") } }
fun main() { val m = mapOf("a" to 1); m.forEach(A()::g) }
// CASE: a suspend overload that takes an entry
suspend fun s(e: Any) { }
fun s(k: String, v: Int) { println("skv") }
fun main() { val m = mapOf("a" to 1); m.forEach(::s) }
// CASE: extensions of the program that take what neither the standard library's nor the member takes
fun List<Int>.forEach(x: Int) { println("int $x") }
fun List<Int>.forEach(s: String) { println("str $s") }
fun List<Int>.forEach(f: (String) -> Unit) { f("fn") }
fun MutableList<Int>.removeIf(f: (String) -> Boolean): Boolean { println("ext"); return f("") }
fun show(s: String) { println("show $s") }
fun main() {
    val xs = listOf(1, 2)
    val f: (String) -> Unit = { println(it) }
    val g: (String) -> Boolean = { true }
    xs.forEach(42); xs.forEach("hi"); xs.forEach(f); xs.forEach { s: String -> println(s) }; xs.forEach(::show); xs.forEach { n: Int -> println(n) }
    val ys = mutableListOf(1, 2)
    ys.removeIf { s: String -> s.isEmpty() }; ys.removeIf(g); ys.removeIf(String::isEmpty); ys.removeIf { n: Int -> n == 1 }
    println(ys)
}
// CASE: members of another type of a smart cast receiver
interface Other { fun forEach(f: (String) -> Unit) }
class Impl : HashMap<String, Int>(), Other { override fun forEach(f: (String) -> Unit) { f("other") } }
fun go(x: Other) { if (x is Map<*, *>) { x.forEach { s: String -> println(s) }; val f: (String) -> Unit = { println(it) }; x.forEach(f) } }
interface InfixForEach { infix fun forEach(f: (Int) -> Unit) }
class Impl2 : ArrayList<Int>(), InfixForEach { override fun forEach(f: (Int) -> Unit) { f(1) } }
fun go2(x: InfixForEach) { if (x is List<*>) { x forEach { println(it) } } }
fun main() { go(Impl()); go2(Impl2()) }
// CASE: type arguments
class MyMap : HashMap<String, Int>() { fun <A, B> forEach(f: (A, B) -> Unit) { println("own") } }
class Node : Iterable<Node> { override fun iterator() = listOf<Node>().iterator(); fun <R> forEach(f: (Int) -> R) { println(f(1)) } }
fun main() {
    val f: (String, Int) -> Unit = { k, v -> println("$k$v") }
    MyMap().forEach<String, Int>(f); MyMap().forEach<String, Int> { k: String, v: Int -> println("$k$v") }
    Node().forEach<String> { "a" }
    listOf(1).forEach<Int> { println(it) }; listOf(1).forEach<Any>(::println); mapOf(1 to 2).forEach<Int, Int> { println(it) }; mapOf(1 to 2).forEach<Int, Int> { (k, v) -> println(k + v) }
}
// CASE: a reference to a property, which the member takes
class C : Iterable<C> { val prop: Int = 1; override fun iterator() = listOf(this).iterator(); fun forEach(f: (C) -> Int) { println("member " + f(this)) } }
fun main() { C().forEach(C::prop) }
// CASE: a reference to a member that an extension hides from calls
class Bag(val n: Int) : Iterable<Int> { override fun iterator() = listOf(n).iterator(); fun forEach(f: (Int) -> Unit) { println("own"); f(n) } }
fun main() {
    val t = RuntimeException("x")
    val f: (Throwable) -> Unit = t::addSuppressed
    try { f(t); println("extension") } catch (e: IllegalArgumentException) { println("member") }
    val g: ((Int) -> Unit) -> Unit = Bag(1)::forEach
    g { println(it) }
}
// CASE: calls on this without its name
class MyMap : HashMap<String, Int>() {
    fun show(e: Map.Entry<String, Int>) { println("entry $e") }
    fun both(k: String, v: Int) { println("$k$v") }
    fun go() { forEach(::show); forEach { println(it) }; forEach { k, v -> println(k + v) }; forEach(::both) }
    inner class In { fun go() { forEach(::show); forEach { println(it) } } }
}
class E(m: String) : Exception(m) { init { addSuppressed(this); println("fine") }; fun add(o: Throwable) { addSuppressed(o) } }
class L : ArrayList<Int>() { fun forEach(f: (Int) -> Unit) { println("own") }; fun go() { forEach { println(it) }; this.forEach { println(it) } } }
fun main() { val m = MyMap(); m["a"] = 1; m.go(); m.In().go(); val e = E("x"); e.add(e); e.add(Exception("y")); println(e.suppressed.size); val l = L(); l.add(4); l.go() }
// CASE: extensions of the program for objects that implement a function type
class Pred : (String) -> Boolean { override fun invoke(s: String) = true }
fun MutableList<Int>.removeIf(p: Pred): Boolean { println("ext"); return p("") }
class Show : (String) -> Unit { override fun invoke(s: String) { println("show") } }
fun List<Int>.forEach(s: Show) { s("") }
fun main() { mutableListOf(1, 2).removeIf(Pred()); val p = Pred(); mutableListOf(1, 2).removeIf(p); listOf(1, 2).forEach(Show()) }
// CASE: extensions of the program for anonymous functions with another result or a receiver
fun MutableList<Int>.removeIf(f: (Int) -> String): String = f(this[0])
fun MutableSet<Int>.removeIf(f: (Int) -> Unit) { f(first()) }
fun List<Int>.forEach(f: String.() -> Unit) { f("ok") }
fun main() {
    println(mutableListOf(1, 2).removeIf(fun(x: Int): String = "s=$x")); mutableSetOf(3).removeIf(fun(x: Int) { println(x) }); listOf(1).forEach(fun String.() { println(this) })
    val xs = mutableListOf(1, 2); xs.forEach(fun(x: Int) { println(x) }); xs.forEach(fun Int.() { println(this) }); println(xs.removeIf(fun(x: Int): Boolean = x == 1)); println(xs)
}
