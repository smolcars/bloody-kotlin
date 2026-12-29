// A lambda in braces on the right side of an elvis gives what its last expression does, not a Unit as the one on the left.
class Toggle(val action: () -> Boolean)
inline fun <reified T> log(x: T): T { print("<${T::class.simpleName}>"); return x }

fun primary(onOpen: (() -> Unit)?, toggle: Toggle?): Any? {
    val primary = onOpen ?: toggle?.let { { it.action() } } ?: return "none"
    return primary()
}

fun number(onOpen: (() -> Long)?, c: Boolean): Any? {
    val primary = onOpen ?: if (c) { { log(1) } } else return "none"
    return primary()
}

fun nested(onOpen: (() -> Unit)?, toggle: Toggle?) = (onOpen ?: toggle?.let { t -> { when { t.action() -> "a"; else -> 2 } } })?.invoke()

fun main() {
    println(primary(null, Toggle { false }))
    println(primary({ println("open") }, null))
    println(primary(null, null))
    println(number(null, true))
    println(number({ 5 }, true))
    println(nested(null, Toggle { false }))
    println(nested({ }, null))
}
