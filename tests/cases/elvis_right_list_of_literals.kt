// The left side of an elvis doesn't decide the literals of a call on the right
// that gives a List or another class of them, though the call takes a lambda.
fun <T, R> list(init: T, f: (T) -> R): List<R> = listOf(f(init))
fun <T, R> pair(x: T, f: (T) -> R): Pair<T, R> = Pair(x, f(x))
fun <T, R> last(x: T, f: (T) -> R): R = f(x)
fun <T, R> lastOrNull(x: T, f: (T) -> R): R? = f(x)
fun say(x: Any?) = println(x?.javaClass?.simpleName + " " + x)

@JvmName("longs")
fun which(x: List<Long>) = "List<Long>"

@JvmName("anys")
fun which(x: List<Any>) = "List<Any>"

fun main() {
    val longs: List<Long>? = null
    val bytes: List<Byte>? = null
    val pairs: Pair<Long, Long>? = null
    val l: Long? = null
    val a = longs ?: list(1) { 1 }
    println(which(a))
    say(a[0])
    say((bytes ?: list(1) { 1 })[0])
    val p = pairs ?: pair(1) { 2 }
    say(p.first)
    say(p.second)
    say((longs ?: listOf(1, 2).runningFold(0) { x, y -> x + y }).last())
    // Longs, by the type that the elvis is expected to have.
    val b: List<Long> = longs ?: list(1) { 1 }
    say(b[0])
    println(which(longs ?: list(1) { 1 }))
    say(l ?: last(1) { 2 })
    say(l ?: lastOrNull(1) { 2 })
}
