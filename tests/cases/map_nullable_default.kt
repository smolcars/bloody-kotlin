// Where a Map's member doesn't take the arguments, the standard library's
// extensions getOrDefault(key, value) and remove(key, value) do.
import java.util.TreeMap
import java.util.concurrent.ConcurrentHashMap

enum class Avatar { A, B; val label = name }

fun <T : Any> orNull(m: Map<String, T>, d: T?): T? = m.getOrDefault("x", d)

fun main() {
  val none: Int? = null
  val m: Map<String, Int> = mapOf("a" to 1)
  println("${m.getOrDefault("a", none)} ${m.getOrDefault("b", none)} ${m.getOrDefault("b", 5)}")
  println("${m.getOrDefault("b", "text")} ${m.getOrDefault(key = "b", defaultValue = null)}")

  val avatars = mapOf("a" to Avatar.A)
  println("${avatars.getOrDefault("z", null)?.label} ${avatars.getOrDefault("z", Avatar.B).label}")
  println(m.getOrDefault("b", m.getOrDefault("c", m.getOrDefault("d", none))))

  val mm = mutableMapOf("a" to 1, "b" to 2)
  println("${mm.remove("a", none)} ${mm.remove("a", 2)} ${mm.remove("a", 1)} $mm")
  val c = ConcurrentHashMap<Long, String>()
  c[1] = "a"
  val s: String? = "a"
  println("${c.remove(1L, s)} ${c.getOrDefault(3L, null)}")
  with(TreeMap(mm)) { println("${getOrDefault("q", none)} ${remove("b", none)} ${getOrDefault("b", 3)}") }
  println("${orNull(m, null)} ${orNull(m, 7)}")
}
