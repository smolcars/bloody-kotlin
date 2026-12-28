// A function whose type only the call around it says is converted to a functional interface or a
// suspend function, before an overload that takes anything.

fun interface Handler { fun handle() }

class Call : () -> Unit { override fun invoke() {} }

class Bus {
    fun on(h: Handler) = "handler"
    fun on(event: Any) = "event"
    operator fun plus(h: Handler) = "handler"
    operator fun plus(event: Any) = "event"
}

fun <T> id(x: T): T = x
fun <T> maybe(x: T): T? = x

fun take(h: Handler) = "handler"
fun take(x: Any?) = "any"
fun run(r: Runnable) = "runnable"
fun run(x: Any?) = "any"
fun later(f: suspend () -> Unit) = "suspend"
fun later(x: Any?) = "any"

fun top() {}

fun <F : () -> Unit> bounded(f: F, c: Boolean) {
    println(take(f))
    println(take(id(f)))
    println(take(if (c) f else f))
}

fun main() {
    val c = "".isEmpty()
    val f: () -> Unit = {}
    val none: (() -> Unit)? = null
    val reference = ::top
    val all: List<() -> Unit> = listOf(f)
    println(Bus().on(all.first()))
    println(Bus().on(all.firstOrNull() ?: all[0]))
    println(Bus() + id(f))
    println(take(id(f)))
    println(take(maybe(f)!!))
    println(take(none ?: id(f)))
    println(take(maybe(f)))
    println(take(if (c) reference else reference))
    println(take(if (c) Call() else Call()))
    println(take(if (c) id(f) else 1))
    println(take(id("s")))
    println(run(id(f)))
    println(run(id(1)))
    println(later(id(f)))
    println(later(if (c) 1 else 2))
    bounded(f, c)
}
