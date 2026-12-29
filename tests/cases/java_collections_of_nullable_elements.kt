// A Java class's type argument that can't be null is a platform type where the expected type fixes it, as that of a MutableList.
import java.util.*
import java.util.concurrent.*
import java.util.concurrent.atomic.AtomicReference
fun <T> id(x: T): T = x
fun take(x: List<String>) = println(x)
class Own<T>(x: Collection<T>) : ArrayList<T>(x)
fun q(s: String?, nn: List<String?>, f: List<String>, m: Map<String, String?>, raw: List<String>) {
  val a: MutableList<String> = LinkedList(listOf(s)); println(a)
  val b: List<String> = ArrayList(listOf("a", id("b"))); println(b)
  val c: List<String?> = ArrayList(listOf(s)); println(c)
  val d: List<String> = ArrayList(Arrays.asList("x")); println(d)
  val e: List<String> = ArrayList(listOf(System.getProperty("java.version")).map { "v" }); println(e)
  val g: List<String> = ArrayList(listOf(System.getProperty("nope.nope"))); println(g)
  val h: List<Any?> = ArrayList(listOf(1, s)); println(h)
  val i: Map<String, String> = HashMap(Collections.singletonMap("a", "b")); println(i)
  val j: Set<String> = TreeSet(setOf("b", "a")); println(j)
  val k: List<Long> = ArrayList(listOf(3)); println(k)
  val l: Map<String, Int?> = HashMap(mapOf("a" to null)); println(l)
  val n: Collection<CharSequence> = ArrayList(setOf("a")); println(n)
  val o: List<List<String?>> = ArrayList(listOf(listOf(s))); println(o)
  val p: Map.Entry<String, String?> = AbstractMap.SimpleEntry("a", s); println(p)
  val r: List<String> = ArrayList(if (s == null) listOf("z") else listOf(s)); println(r)
  val t: List<String> = Own(listOf("o")); println(t)
  val u: List<String> = ArrayList(listOfNotNull(s)); println(u)
  if (s != null) { val v: List<String> = ArrayList(listOf(s)); println(v) }
  val w: Callable<String> = FutureTask({ "x" }, null).let { Callable { "y" } }; println(w.call())
  val x: AtomicReference<String?> = AtomicReference(null); println(x)
  val y: List<String> = ArrayList(emptyList()); println(y); val z: Collection<String> = ArrayList(id(emptyList())); println(z)
}
fun main() { more("s", listOf("n")); q("s", listOf("n"), listOf("f"), mapOf(), listOf()); q(null, listOf(null), listOf("f"), mapOf(), listOf()) }
fun more(s: String?, nn: List<String?>) {
  val a: MutableList<String> = LinkedList(nn); println(a)
  val b: ArrayDeque<String> = ArrayDeque(nn); println(b)
  val c: MutableMap<String, String> = HashMap(mapOf("a" to s)); println(c)
  val d: MutableCollection<String> = id(ArrayList(listOf(s))); println(d)
}
