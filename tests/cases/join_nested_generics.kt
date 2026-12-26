import java.util.*

// The type of two deep generic classes takes no time or memory that doubles with each level.
fun main() {
    val x: HashSet<HashSet<HashSet<HashSet<HashSet<HashSet<HashSet<HashSet<HashSet<HashSet<HashSet<HashSet<Int>>>>>>>>>>>>? = null
    val y: TreeSet<TreeSet<TreeSet<TreeSet<TreeSet<TreeSet<TreeSet<TreeSet<TreeSet<TreeSet<TreeSet<TreeSet<String>>>>>>>>>>>>? = null
    val a = if (System.nanoTime() > 0) x else y
    println(a)
    println(listOf(x, y))
}
