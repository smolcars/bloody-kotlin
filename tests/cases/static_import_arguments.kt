// Imported static methods called in an argument that is checked ahead of its call, and again
// with it.
import java.lang.String.join
import java.lang.String.valueOf
class V(val n: Int)
operator fun String.compareTo(v: V): Int = length.compareTo(v.n)
fun main() {
    println("abcd".compareTo(valueOf(3)))
    println("abcd" < V(9))
    println(buildList { add("abcd".compareTo(valueOf(3))); add("abcd".compareTo(join("-", "a", "b"))) })
    val a: Any = 3
    println("abcd".compareTo(valueOf(a as Int)))
}
