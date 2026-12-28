// null!! has the type that is expected of it, so what comes after it isn't dead code.
fun number(): Int = null!!
fun <T> generic(): T { return null!! }
fun branch(c: Boolean): Long = if (c) null!! else 5
fun failed(f: () -> Any?) = try { "${f()}" } catch (e: NullPointerException) { "null" }

fun main() {
    println(failed { number() })
    println(failed { generic<String>() })
    println(failed { branch(true) } + branch(false))
    println(failed { val x: Int = null!!; x + 1 })
    println(failed { val x: Double = null ?: null!!; x })
    println(failed { val x: UInt = null!!; x })
}
