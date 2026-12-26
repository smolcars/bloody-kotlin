// The argument of an operator extension on a String is as any call's, a branch too.
operator fun String.minus(x: Any?): String = x?.javaClass?.simpleName ?: "null"
operator fun String.times(x: Long) = "long:$x"
operator fun String.div(x: Any?) = "any:" + x?.javaClass?.simpleName
operator fun String?.compareTo(x: Any?): Int = if (x is Int) 1 else -1

@Suppress("UNCHECKED_CAST")
fun <T> make(): T = 42 as T

fun main() {
    val c = true
    println("a" - (if (c) make() else make()))
    println("a" * (if (c) 1 else 2))
    println("a" / (if (c) 1L else null))
    val s: String? = "q"
    println(s < (if (c) 1 else "2"))
    println("b" > (if (c) "a" else "c"))
    println("b" + (if (c) "a" else "c"))
    println("b" + (if (c) 1 else null))
}
