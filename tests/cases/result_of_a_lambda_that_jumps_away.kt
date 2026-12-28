// A result that never comes, as its finally returns, has no number type.
fun direct(): Int { val y = run out@{ return@out (try { 1!! } finally { return 9 }) } }

fun branches(c: Boolean, l: Long): Int { val y = run out@{ return@out (try { if (c) 1!! else l } finally { return 9 }) } }

fun main() {
    println(direct())
    println(branches(true, 5))
    println(branches(false, 5))
}
