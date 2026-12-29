// REJECT: type mismatch: inferred type is ArrayList<String?> but List<String> was expected
// The elements of the list inside can be null, those of the read-only collection can't.
import java.util.*
fun <T> id(x: T): T = x
fun q(s: String?, n: Int?, m: Map<String, String?>, nn: List<String?>) {
  val a: List<String> = ArrayList(listOf(s))
  val b: List<String> = ArrayList(nn)
  val c: Map<String, String> = HashMap(m)
  val d: Set<Int> = HashSet(listOf(n))
  val e: List<String> = id(ArrayList(listOf(s)))
  val f: Collection<String> = ArrayList(setOf(s, "a"))
  val g: Iterable<Any> = ArrayList(listOf(s))
  // A null also stays between a class that K2 knows by name and another function of Java.
  val h: List<String> = Collections.unmodifiableList(ArrayList(nn))
  val i: List<String> = ArrayList(Collections.singletonList(s))
  val j: Map<String, String> = TreeMap(Collections.unmodifiableMap(m))
  val k: List<String> = ArrayList(id(Vector(nn)))
  val l: List<String> = Vector(nn.toMutableList())
  val o: List<Int> = Vector(listOf(1, null))
  val r: Collection<String> = Vector(ArrayList(listOf(s)))
}
fun ret(s: String?): List<String> = ArrayList(listOf(s))
fun main() {}
