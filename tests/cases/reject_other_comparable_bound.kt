// REJECT: Comparable<Int>
// The other branch's Long isn't within T's bound, a Comparable of the literal's Int.

fun <T : Comparable<U>, U> other(a: T, b: U): T = a

fun f(c: Boolean, l: Long) {
    println(if (c) other(1, 2) else l)
}
