// REJECT: missing
// The calls of an argument that has an error aren't checked twice at every level.

fun <T> id(t: T): T = t

fun f(c: Boolean) {
    val x: Long = id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) id(if (c) missing else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1) else 1)
}
