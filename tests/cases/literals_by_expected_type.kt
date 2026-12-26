// The type expected of a call decides what an integer literal is in a branch of
// its argument, through the calls between them too, whether or not that call's
// type parameter is reified.

import java.util.Optional

inline fun <reified T> log(d: T): T {
    print("${T::class.simpleName} ")
    return d
}

fun <T> id(a: T) = a
fun <T> two(a: T, b: T) = a
fun <T> list(x: T): List<T> = listOf(x)
fun <T : Any> notNull(x: T?): T = x!!
fun <K, V> second(k: K, v: V): V = v
class Box<T>(val v: T)
class Out<out T>(val v: T)
class P(val x: Long) {
    var y: Long = 0
    var list: List<Long> = listOf()
}

val l = 5L
val b: Byte = 3
val none: Long? = null
val c = l == 5L

fun show(x: Any?) = println("${x?.javaClass?.simpleName} $x")
fun result(): List<Long> = listOf(if (c) log(1) else l)
fun default(x: Long = id(if (c) log(1) else l)) = x

fun f(x: Long) = "Long"
fun f(x: Any) = "Any"
fun h(x: List<Long>) = "List<Long>"
fun h(x: Any) = "Any"
fun <T> g(x: Long, y: T) = "Long"
fun <T> g(x: Any, y: T) = "Any"

fun main() {
    val a1: Long = id(if (c) log(1) else l)
    show(a1)
    val a2: Set<Long> = setOf(l, if (c) log(1) else l)
    println(a2.map { it::class.simpleName })
    val a3: List<List<Long>> = list(list(if (c) log(1) else l))
    println(a3[0][0])
    val a4: Map<Long, Long> = mapOf(1L to (if (c) log(1) else l))
    show(a4[1L])
    val a5: Box<Long> = Box(if (c) log(1) else l)
    show(a5.v)
    val a6: Byte = id(when { c -> log(1); else -> b })
    show(a6)
    val a7: Long = notNull(if (c) log(1) else l)
    show(a7)
    val a8: ULong = id(if (c) log(1u) else 3uL)
    show(a8)
    val a9: Optional<Long> = Optional.of(if (c) log(1) else l)
    show(a9.get())
    val p = P(id(if (c) log(1) else l))
    p.y = id(id(if (c) log(1) else l))
    p.list = listOf(if (c) log(1) else l, 7)
    println("${p.x} ${p.y} ${p.list} ${result()} ${default()}")

    // Where every branch is a literal.
    val b1: Long = id(if (c) id(1) else id(2))
    val b2: Long? = id(if (c) log(1) else null)
    val b3: Long = two(if (c) log(1) else 2, 3)
    val b4: Long = id(try { log(1) } finally {})
    val b5: Long = id(if (!c) 3 else if (c) log(1) else 2)
    val b6: Long = id(if (!c) l else if (c) id(1) else 2)
    show(b1)
    show(b2)
    show(b3)
    show(b4)
    show(b5)
    show(b6)

    // An elvis that has the type expected of it, and one that has none.
    val e1: Long = none ?: id(if (c) log(1) else l)
    val e2: List<Long> = list(none ?: log(1))
    val e3 = none ?: id(if (c) log(1) else l)
    show(e1)
    println(e2)
    show(e3)

    // Not where another type is expected, or of another type parameter.
    val n1: Any = id(if (c) log(1) else l)
    val n2: List<Number> = list(if (c) log(1) else l)
    val n3: Map<Long, Any> = mapOf(1L to (if (c) log(1) else l))
    val n4: Out<Any> = Out(if (c) log(1) else l)
    val n5: Long = second(if (c) log(1) else l, l)
    show(n1)
    show(n2[0])
    show(n3[1L])
    show(n4.v)
    show(n5)

    // An overload's parameter type does.
    println(f(id(if (c) log(1) else l)))
    println(f(id(id(if (c) log(1) else l))))
    println(h(list(if (c) log(1) else l)))
    println(g(id(if (c) log(1) else l), 1))
}
