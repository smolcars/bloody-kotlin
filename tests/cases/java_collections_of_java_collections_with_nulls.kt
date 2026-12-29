// The nulls of a Java collection inside of another, and one beside an integer literal, get through to a type that has none.
import java.util.*
fun <T> id(x: T): T = x
fun take(x: List<String>) = println(x)
fun a(nn: List<String?>): List<String> = ArrayList(ArrayList(nn))
fun b(): List<Int> = ArrayList(listOf(1, null))
fun c(m: Map<String, String?>): Map<String, String> = HashMap(TreeMap(m))
fun q(s: String?, nn: List<String?>, c: Boolean) {
  val a: List<String> = ArrayList(ArrayList(listOf(s))); println(a)
  val b: List<String> = LinkedList(LinkedHashSet(nn)); println(b)
  val d: List<String> = ArrayList(id(ArrayList(nn))); println(d)
  val e: List<String> = ArrayList(nn.toMutableList()); println(e)
  val f: List<String> = ArrayList(Collections.unmodifiableList(ArrayList(nn))); println(f)
  val h: List<Long> = ArrayList(listOf(if (c) 1 else null)); println(h)
  val i: Map<String, Long> = HashMap(mapOf("a" to 1, "b" to null)); println(i)
  val j: List<ULong> = ArrayList(listOf(1u, null)); println(j)
  val o: Collection<String> = Vector(java.util.ArrayDeque(nn.filterNotNull())); println(o)
  val p: List<String> = Collections.unmodifiableList(Arrays.asList(s)); println(p)
  val r: List<String> = ArrayList(Collections.unmodifiableList(ArrayList(nn))); println(r)
  val t: List<String> = ArrayList(Vector(Vector(nn))); println(t)
  take(ArrayList(listOf(s))); take(Collections.singletonList(s))
}
fun main() {
  println(a(listOf("a", null))); println(b()); println(c(mapOf("a" to null)))
  q("s", listOf("n", null), true); q(null, listOf(null), false)
}
