// A safe call whose lambda gives its type is flexible where Java's generic class takes
// it, as is a primitive, so the pair is one of non-null types too.
// FILE: Two.java
public class Two<F, S> {
    public final F first;
    public final S second;
    public Two(F f, S s) { first = f; second = s; }
    public String toString() { return first + "," + second; }
}
// FILE: Main.kt
typealias Range = Two<Long, Long>

class Model {
    private var cur: Range? = null
    fun select(d: Range?) {
        val a = d?.let { Two(d.first, d.second?.let { it + 5 - 1 }) }
        cur = a
        println(cur)
    }
}

fun strings(p: Two<String, String>) = p.first.length + (p.second as String?).orEmpty().length
fun some(p: Two<String, Int?>) = p.second

fun main() {
    Model().select(Two(1L, 2L))
    Model().select(null)
    val s: String? = "ab"
    val none: String? = null
    println(strings(Two("x", s?.let { it + "c" })))
    println(strings(Two("x", none?.let { it + "c" })))
    val p = Two("n", s?.let { it.length })
    println(some(p))
    val q = Two("n", s?.length)
    println(some(q))
}
