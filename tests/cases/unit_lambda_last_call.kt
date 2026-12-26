import kotlin.reflect.typeOf

inline fun <T, reified R> T.show(f: (T) -> R): R {
    println(typeOf<R>().toString().substringBefore(" ("))
    return f(this)
}
inline fun <reified R> plain(f: () -> R): R {
    println(typeOf<R>().toString().substringBefore(" ("))
    return f()
}
fun take(f: () -> Unit) = f()
fun length(text: String) = text.length
class Node(val text: String?, val next: Node?) {
    fun size() = 7
}

// The last call of a lambda that returns Unit is a Unit too where its arguments
// let it, and so are the lambdas it takes. An Int that a reference gives isn't.
fun main() {
    val text: String? = "abc"
    val node = Node("x", Node("y", null))
    take { "a".show { 1 } }
    take { text?.show { length(it) } }
    take { plain { 1 } }
    take { node.next?.text?.show { 1 } }
    take { text?.show { it.show { 2 } } }
    take { text?.show(::length) }
    take { text?.let { it.show { 1 } } }
    take { text?.run { show { 1 } } }
    take { text!!.show { null } }
    take { node.next?.size()?.show { it } }
    take { text?.show { { 1 } } }
    take { text?.show<String, Int> { 1 } }
    val f: () -> Unit = { text?.show { 1 } }
    f()
    listOf(1).forEach { text?.show { 1 } }
    text?.show { 1 }
    val g = { text?.show { 1 } }
    println(g())
}
