import java.util.*
import l.*

// What a Java map's get, put and remove return is null for a key it doesn't have.
class M : HashMap<String, Int>() {
    fun f() { println(super.get("a")); println(get("b")); println(super.put("a", 1)); println(put("c", 3)); println(super.remove("b")); println(remove("q")) }
    override fun put(key: String, value: Int): Int? { println("put"); return super.put(key, value) }
    override fun remove(key: String): Int? = super.remove(key)
}
class T : TreeMap<Int, Long>() {
    override fun get(key: Int): Long? = super.get(key)
    fun h() { println(put(1, 2L)); println(this[7]) }
}
fun main() {
    M().f(); T().h()
    val m = HashMap<String, Int>()
    val r = m.put("a", 1); println(r); println(r == null)
    val x = m.put("a", 5) ?: 7; println(x)
    println("${m.put("b", 1)}"); println(listOf(m.put("c", 2), m.remove("c"), m.remove("d")))
    val o = m.put("e", 1) ?: -1; println(o)
    val p = Properties(); println(p.put("a", "b")); println(p.remove("a")); println(p.get("z"))
    // A put(String, int) beside the Map's put(K, V) is Java's own.
    val my: String = MyMap().put("a", 1); val ints: String = IntMap().put(1, "a"); println(my + ints)
}
// FILE: l/MyMap.java
package l;
public class MyMap extends java.util.HashMap<String, Integer> { public String put(String k, int flags) { return "my:" + k + flags; } }
// FILE: l/IntMap.java
package l;
public class IntMap extends java.util.HashMap<Integer, String> { public String put(int k, String v) { return "int:" + k + v; } }
