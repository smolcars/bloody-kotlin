// An operator that ends a branch in a () -> Any is still the call that its operands belong to.
fun any(f: () -> Any): Any = f()
operator fun Long.plus(x: Any) = "ext:$x"

fun main() {
    val l = 5L
    for (c in listOf(true, false)) for (d in listOf(true, false)) {
        println(any { if (c) { (if (d) 1u else 1!!) in 1..l } })
        println(any { when { c -> { l + (if (d) 1u else 300) } } })
        println(any { if (c) { l + (if (d) 1u else 300) } else 2 })
    }
}
