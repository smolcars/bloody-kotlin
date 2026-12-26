// The left side of an elvis gives a literal of the call on its right a type
// before the call's lambda is checked.
fun <T> load(d: T, f: (T) -> T): T = f(d)
fun <T> pair(d: T, f: () -> Unit): T { f(); return d }
fun name(x: Any?) = x?.javaClass?.simpleName + " " + x
val stored: Long? = null

class Settings { fun get() = stored ?: load(0) { it } }

fun main() {
    val total = stored ?: listOf(2000000000, 2000000000).fold(0) { a, x -> a + x }
    println(total)
    val next: Long = total + 1
    val got: Long = Settings().get()
    println("$next $got")
    val longs: List<Long>? = null
    val longest = longs?.firstOrNull() ?: listOf("a", "bb").fold(0) { n, x -> maxOf(n, x.length.toLong()) }
    println(name(longest))
    val c = stored == null
    println(name(stored ?: pair(1) { }) + ", " + name(stored ?: if (c) pair(1) { } else 2) + ", " + name(stored ?: run { pair(1) { } }))
    val byte: Byte? = null
    val unsigned: ULong? = null
    println(name(byte ?: load(2) { it }) + ", " + name(unsigned ?: load(1u) { it + 1u }))
    // Not where the left side has no such type.
    val any: Any? = null
    val number: Number? = null
    val text: String? = null
    val a = any ?: listOf(1, 2).fold(0) { x, y -> x + y }
    val n = number ?: listOf(1, 2).fold(0) { x, y -> x + y }
    val t = text ?: listOf(1, 2).fold(0) { x, y -> x + y }
    println(name(a) + ", " + name(n) + ", " + name(t))
}
