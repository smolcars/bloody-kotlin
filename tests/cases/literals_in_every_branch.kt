// Integer literals in every branch of an argument, some of them in calls, are what the
// first overload that takes one wants: an Int if there is one for it, otherwise a Long.

fun <T> id(x: T): T = x
inline fun <reified T> log(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun <T> lambda(x: () -> T): T = x()
fun <T> second(a: T, b: T): T = b

fun show(x: Long) = println("Long $x")
fun show(x: Any) = println("Any ${x.javaClass.simpleName} $x")
fun orNull(x: Long?) = println("Long? $x")
fun orNull(x: Any?) = println("Any? ${x?.javaClass?.simpleName} $x")
fun send(x: Int) = println("Int $x")
fun send(x: Long) = println("Long $x")
fun send(x: Any) = println("Any ${x.javaClass.simpleName} $x")
fun pair(x: Long, y: String) = println("Long $x $y")
fun pair(x: Any, y: Any) = println("Any ${x.javaClass.simpleName} $x $y")

fun both(x: Int, y: Long) = println("Int $x Long $y")
fun both(x: Any, y: Any) = println("Any $x ${y.javaClass.simpleName} $y")
fun three(x: Long, y: String) = println("Long $x $y")
fun three(x: Any, y: String) = println("Any ${x.javaClass.simpleName} $x $y")
fun three(x: Any, y: Int) = println("Any ${x.javaClass.simpleName} $x Int $y")
val five: Int get() = 5
fun sameOther(x: Long, y: List<String>) = println("Long $x $y")
fun sameOther(x: Any, y: List<String>) = println("Any ${x.javaClass.simpleName} $x $y")
fun nullOrNot(x: Long?) = println("Long? $x")
fun nullOrNot(x: Long) = println("Long $x")
fun nullOrNot(x: Any?) = println("Any? ${x?.javaClass?.simpleName} $x")
fun all(vararg x: Long) = println("Long ${x.toList()}")
fun all(vararg x: Any) = println("Any ${x.toList()}")

val names = listOf("s")

fun long(x: Long) = println("only Long $x")
fun short(x: Short?) = println("only Short $x")
class Box(val x: Long)

// What one parameter's type gives the literals, a branch in a branch keeps.
fun nested(first: Boolean, n: Int, total: Long) {
    long(if (first) 0 else if (n == 1) id(1) else 2)
    long(if (first) id(0) else when (n) { 1 -> 1; else -> 2 })
    long(when { first -> 0; else -> if (n == 1) id(1) else 2 })
    long(if (first) total else if (n == 1) id(1) else 2)
    long(if (first) 0 else if (n == 1) log(1) else 2)
    long(if (!first) { if (n == 1) lambda { 1 } else 2 } else 0)
    short(if (first) 0 else if (n == 1) id(1) else 2)
    println(Box(if (first) 0 else if (n == 1) id(1) else 2).x)
    println(id<Long>(if (first) 0 else if (n == 1) id(1) else 2))
}

fun branches(first: Boolean, n: Int) {
    show(if (first) id(1) else 2)
    show(if (first) 1 else id(2))
    show(if (first) id(1) else id(2))
    show(if (first) 1 else log(2))
    show(if (first) 1 else second(2, id(3)))
    show(if (first) 1 else lambda { 2 })
    show(if (first) 1 else run { 2 })
    show(when (n) { 0 -> 1; 1 -> id(2); else -> log(3) })
    show(try { id(n.toString().length / n); id(1) } catch (e: ArithmeticException) { 2 })
    orNull(if (first) 1 else id(2))
    send(if (first) 1 else id(2))
    send(if (first) 1 else lambda { 2 })
    pair(if (first) 1 else id(2), "s")
    pair(if (first) 1 else id(2), 's')
    both(1, if (first) 1 else id(2))
    both("s", if (first) 1 else id(2))
    three(if (first) 1 else id(2), "s")
    three(if (first) 1 else id(2), five)
    sameOther(if (first) 1 else id(2), names)
    nullOrNot(if (first) 1 else id(2))
    all(1, if (first) 1 else id(2))
    show(if (first) 1 else if (n == 1) id(2) else 3)
    // not only integer literals
    show(if (first) 1 else id(2u))
    show(if (first) 1 else id("s"))
    show(if (first) 1 else id(2.5))
    show(if (first) 1 else id(n))
    show(if (first) 1 else second("s", id(2)))
    // the value of a variable is an Int
    val x = if (first) 1 else id(2)
    show(x)
}

fun main() {
    branches(true, 0)
    branches(false, 1)
    branches(false, 2)
    nested(true, 0, 9)
    nested(false, 1, 9)
    nested(false, 2, 9)
}
