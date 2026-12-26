// An integer literal passed for a T : Comparable<Long> is a Long where the outer call,
// another branch or the expected type has one, and an Int that is a Comparable<Long>
// where nothing does.

fun <T : Comparable<Long>> bound(x: T): T = x
inline fun <reified T : Comparable<Long>> reified(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun <T : Comparable<U>, U> other(a: T, b: U): T = a
fun <T : Long> long(x: T): T = x
fun <T> id(x: T): T = x

fun show(x: Long) = println("Long $x")
fun show(x: Any) = println("Any ${x.javaClass.simpleName} $x")
fun some(x: Long) = println("Long $x")
fun some(x: String) = println("String $x")
fun compare(x: Long) = println("Long $x")
fun compare(x: Comparable<Long>) = println("Comparable ${x.javaClass.simpleName}")
fun orNull(x: Long?) = println("Long? $x")
fun orNull(x: Any?) = println("Any? $x")

val total = 5L
val none: Long? = null

fun calls(first: Boolean) {
    show(bound(2))
    show(reified(2))
    show(id(bound(2)))
    some(bound(2))
    some(reified(2))
    compare(bound(2))
    compare(reified(2))
    show(none ?: bound(2))
    orNull(none ?: reified(2))
    show(other(1, total))
    val a = if (first) bound(2) else total
    println("${a.javaClass} $a")
    val b: Long = if (first) bound(2) else total
    println(b)
    val c: Long = bound(2)
    println(c)
    val d: Comparable<Long> = long(1)
    println(d.javaClass.simpleName)
    val e: Any = bound(2)
    println(e.javaClass.simpleName)
}

fun main() {
    calls(true)
    calls(false)
}
