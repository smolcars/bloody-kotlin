// The common type of a Java list, a (Mutable)List<E>!, and a nullable Kotlin
// one: it takes a read-only list, and may be null.
// FILE: J.java
import java.util.*;
class J {
    static List<Integer> list() { return new ArrayList<>(List.of(1)); }
    static List raw() { return new ArrayList<>(List.of("r")); }
    static Map<String, Integer> map() { return new HashMap<>(Map.of("k", 1)); }
    static String text() { return "t"; }
}
// FILE: Main.kt
fun <T> select(vararg x: T): T = x.last()
fun <T> none(x: T): T? = null

fun main() {
    val java = J.list()
    val mutable: MutableList<Int> = mutableListOf(2)
    val read: List<Int> = listOf(3)
    val nullable = select(read, null)
    val nullableMutable = select(mutable, null)
    println(select(mutable, java, none(read))?.size)
    println(select(nullable, java)?.size)
    println(select(java, nullable, read)?.size)
    println(select(none(read), java, mutable)?.first())
    println(select(nullableMutable, java)?.size)
    println(select(java, nullableMutable, read)?.size)
    val raw = J.raw()
    println(select(read, raw, nullableMutable)?.size)
    println(select(none(mutable), raw)?.size)
    println(select(none(read), raw, read)?.size)
    println(select(mapOf("a" to 2), J.map(), none(mapOf("b" to 3)))?.size)
    println(select(J.map(), none(mutableMapOf("b" to 3)), mapOf("a" to 2))?.size)
    println(select(none(1 as Any), J.text())?.hashCode() != null)
    val branch = if (java.size == 1) java else if (read.isEmpty()) none(read) else read
    println(branch?.size)
}
