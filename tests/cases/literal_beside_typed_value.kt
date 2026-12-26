// A value beside an integer literal of the same type parameter gives the literal its
// type: neither another branch nor the call around it decides it any more.

fun <T> at(x: List<T>, d: T): T = x.firstOrNull() ?: d
inline fun <reified T> reifiedAt(x: List<T>, d: T): T = x.firstOrNull() ?: d
fun <T> second(a: T, b: T): T = b
inline fun <reified T> log(t: T): T = t
fun <T> id(t: T): T = t
fun <T> run1(x: () -> T): T = x()
fun <T : Comparable<T>> larger(a: T, b: T): T = if (a > b) a else b
inline fun <reified T : Comparable<T>> reifiedLarger(a: T, b: T): T = if (a > b) a else b

fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"
fun show(x: Long) = println("Long $x")
fun show(x: Any) = println("Any ${name(x)}")
fun orNull(x: Long?) = println("Long? $x")
fun orNull(x: Any?) = println("Any? ${name(x)}")
fun send(x: Int) = println("Int $x")
fun send(x: Long) = println("Long $x")
fun send(x: Short) = println("Short $x")

val sizes = listOf(5L)
val shorts = listOf<Short>(5)
val maybe = listOf<Long?>(null)
val any = listOf<Any>("s")
val total = 7L
val none: Long? = null

fun branches(empty: Boolean) {
    show(if (empty) 0 else at(sizes, 0))
    show(if (empty) 0 else reifiedAt(sizes, 0))
    show(if (empty) reifiedAt(sizes, 0) else 0)
    show(if (empty) 0 else sizes.getOrElse(0) { 0 })
    show(if (empty) 0 else second(total, id(0)))
    show(if (empty) 0 else second(total, log(0)))
    show(if (empty) 0 else at(any, 0))
    orNull(if (empty) 0 else at(maybe, 0))
    orNull(if (empty) null else reifiedAt(sizes, 0))
    send(if (empty) 0 else at(sizes, 0))
    send(if (empty) 0 else reifiedAt(shorts, 0))
    send(when { empty -> 0; else -> runCatching { total }.getOrDefault(0) })
    send(try { reifiedAt(sizes, 0) } catch (e: IllegalStateException) { 0 })
    println(maxOf(if (empty) 0 else reifiedAt(sizes, 0), total))
    println(Math.max(total, if (empty) 0 else sizes.getOrElse(0) { 0 }))
    println(Math.abs(if (empty) 0 else at(sizes, 0)))
    println(total + (if (empty) 0 else sizes.getOrElse(0) { 0 }))
    show(id(if (empty) 0 else reifiedAt(sizes, 0)))
    show(log(if (empty) 0 else at(sizes, 0)))
    println(name(run1 { if (empty) 0 else at(sizes, 0) }))
    println(name(listOf(if (empty) 0 else at(sizes, 0), 1)[1]))
    val x = if (empty) 0 else reifiedAt(sizes, 0)
    println(name(x))
    val y = if (empty) "s" else at(sizes, 0)
    println(name(y))
}

// A Comparable<T> infers the literal together with the other argument, behind an
// elvis or a branch as well.
fun compared(empty: Boolean) {
    println(name(larger(none ?: log(1), total)))
    println(name(larger(total, none ?: log(9))))
    println(name(larger(if (empty) log(9) else total, total)))
    println(name(larger(larger(none ?: log(9), total), total)))
    println(name(reifiedLarger(none ?: log(9), total)))
    show(if (empty) 0 else larger(none ?: log(9), total))
}

// An Int that a reified type parameter settles first, unless the call has to be a Long.
fun reified(empty: Boolean) {
    println(name(second(total, log(0))))
    show(second(total, log(0)))
    show(second(total, log(id(0))))
    show(if (empty) 0 else second(total, log(0)))
    show(if (empty) log(0) else at(sizes, log(0)))
    send(if (empty) 0 else second(total, log(0)))
    println(Math.max(total, if (empty) 0 else second(total, log(0))))
    println(total + (if (empty) 0 else at(sizes, log(0))))
    println(3 + (if (empty) 0 else second(total, log(0))))
    show(sizes.getOrElse(0) { log(0) })
    show(if (empty) 0 else sizes.getOrElse(1) { log(0) })
    println(name(run1 { second(total, log(0)) }))
}

fun main() {
    branches(true)
    branches(false)
    compared(true)
    compared(false)
    reified(true)
    reified(false)
}
