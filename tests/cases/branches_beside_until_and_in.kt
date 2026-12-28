// The right side of until, downTo and step and the left side of in are arguments of calls.
fun show(c: Boolean, l: Long, i: Int) {
    println(l until (if (c) 1!! else -(-2147483648)))
    println(l until (1!! ?: l))
    println(i downTo (if (c) 1!! else l))
    println(0L..10L step (if (c) 1!! else l))
    println((if (c) 1u else 1!!) in 1..l)
    println((if (c) 1 else l) !in 1L..4L)
}

fun main() {
    show(true, 5, 6)
    show(false, 5, 6)
}
