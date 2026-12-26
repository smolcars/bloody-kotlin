// The literals of a when without an else, of an enum, a sealed class or a
// Boolean, are as open as those of an if.
fun kind(x: Any?) = x?.javaClass?.simpleName + " " + x
fun f(x: Any) = "Any " + kind(x)
fun f(x: Long) = "Long " + kind(x)
fun g(x: Int) = "Int"
fun g(x: Long) = "Long"
fun h(x: Long) = "Long"
fun i(x: Long, y: String) = "Long String"
fun i(x: Any, y: Any) = "Any Any"
fun <T> two(a: T, b: T) = kind(a)
fun <T> id(a: T) = a

enum class E { A, B }
sealed interface S
object X : S
object Y : S

class C {
    operator fun plus(x: Long) = "Long"
    operator fun plus(x: Any) = "Any"
    operator fun get(x: Byte) = "Byte"
}

fun main() {
    val t = System.nanoTime() != 0L
    val e = E.values()[0]
    val s: S = if (t) X else Y
    val l = 5L
    val none: Long? = if (t) null else l
    println(f(when (t) { true -> 1; false -> 2 }))
    println(f(when (e) { E.A -> 1; E.B -> 2 }))
    println(f(when (s) { is X -> 1; Y -> 2 }))
    println(f(when (t) { true -> 1; false -> if (t) 2 else 3 }))
    println(f(if (t) 1 else when (e) { E.A -> 1; E.B -> 2 }))
    println(f(when (val z = e) { E.A -> z.ordinal; E.B -> 2 }))
    println(g(when (e) { E.A -> 1; E.B -> 2 }) + " " + h(when (e) { E.A -> 1; E.B -> 2 }) + " " + i(when (e) { E.A -> 1; E.B -> 2 }, ""))
    println((C() + when (e) { E.A -> 1; E.B -> 2 }) + " " + C()[when (e) { E.A -> 1; E.B -> 2 }])
    println(two(when (e) { E.A -> 1; E.B -> 2 }, l) + ", " + two(l, when (e) { E.A -> 1; E.B -> 2 }))
    println(kind(listOf(l, when (e) { E.A -> 1; E.B -> 2 })[1]) + ", " + kind(none ?: when (e) { E.A -> 1; E.B -> 2 }))
    println(kind(if (t) when (e) { E.A -> 1; E.B -> 2 } else l) + ", " + kind(when (e) { E.A -> 1; E.B -> l }))
    val a: Long = when (e) { E.A -> 1; E.B -> 2 }
    println(kind(a) + ", " + kind(id(when (e) { E.A -> 1; E.B -> 2 })))
}
