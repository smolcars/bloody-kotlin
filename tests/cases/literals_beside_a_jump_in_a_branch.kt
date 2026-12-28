// The elvis is an Int for kotlinc, but its literal is a Long, and the block takes it as one.
fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"

fun jump(c: Boolean): Any? {
    val x: Long? = if (c) { 300 ?: return 5 } else throw IllegalStateException("no")
    return x
}

fun byte(c: Boolean, b: Byte?): Any? {
    val x: Byte? = try { if (c) 1 else return "left" } finally { print("") } ?: b
    return x
}

fun main() {
    println(name(jump(true)))
    println(name(try { jump(false) } catch (e: IllegalStateException) { e.message }))
    println(name(byte(true, 7)) + ", " + name(byte(false, 7)))
}
