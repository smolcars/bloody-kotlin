// REJECT: missing
// The calls of an argument that has an error aren't checked twice at every level.

fun <T> id(t: T): T = t

fun f(c: Boolean) {
    val x: Long = id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) missing else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1)
}

fun <T> late(x: Long, y: T): T = y

fun chainOfLongs(c: Boolean) {
    val x: Long = late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) late(if (c) missing else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0) else 1, 0)
}
