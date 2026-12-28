// REJECT: intersection
// The argument of `requireNotNull` is typed with that call, not on its own.

inline fun <reified T> name(x: T) = println(T::class.simpleName + x)
fun <T> maybe(x: T): T? = x

fun main() {
    val on = "".isEmpty()
    val long = 7L
    val x = requireNotNull(if (on) maybe(1) else long)
    name(x)
}
