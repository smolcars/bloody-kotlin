// A class over a Java collection overrides members with its own types:
// calls through the interface reach them, also with an Int key, and a
// null or another type gets the bridge's result, as with kotlinc.

class Ints : HashMap<Int, Long>() {
  override fun containsKey(key: Int) = true
  override fun get(key: Int): Long? = key + 100L
  override fun containsValue(value: Long) = value > 5
}
class Defaults : HashMap<String, Int>() {
  override fun getOrDefault(key: String, defaultValue: Int) = 42
  override fun remove(key: String, value: Int) = value == 7
  override fun containsKey(key: String) = true
}
open class Base : HashMap<String, Int>()
class Below : Base() { override fun getOrDefault(key: String, defaultValue: Int) = 43 }
class Longs : ArrayList<Long>() {
  override fun contains(element: Long) = true
  override fun indexOf(element: Long) = 7
  override fun remove(element: Long) = true
}
class NullKeys : HashMap<String?, Int?>() {
  override fun containsKey(key: String?) = key == null
  override fun getOrDefault(key: String?, defaultValue: Int?) = -1
}
class Bounded<K : CharSequence?> : HashMap<K, Int>() { override fun containsKey(key: K) = key == null }

fun main() {
  val ints: Map<Int, Long> = Ints()
  println("${ints.containsKey(1)} ${ints[1]} ${ints.containsValue(6)} ${ints.containsValue(4)}")
  println("${(ints as Map<Int?, Long?>).containsKey(null)} ${ints[null]} ${(ints as Map<*, *>).containsKey("x" as Any?)}")

  val d: MutableMap<String, Int> = Defaults()
  println("${d.getOrDefault("a", 1)} ${d.remove("a", 7)} ${d.remove("a", 8)}")
  val n = d as MutableMap<String?, Int?>
  println("${n.getOrDefault(null, 3)} ${n.remove(null, 7)} ${n.remove("a", null)} ${n.containsKey(null)}")
  println((Below() as Map<String, Int>).getOrDefault("a", 1))

  val l: MutableList<Long> = Longs()
  println("${l.contains(1)} ${l.indexOf(1)} ${l.remove(1L)} ${(l as List<Long?>).indexOf(null)}")

  val k: Map<String?, Int?> = NullKeys()
  println("${k.containsKey(null)} ${k.containsKey("a")} ${k.getOrDefault(null, null)}")
  println((Bounded<String?>() as Map<String?, Int>).containsKey(null))
}
