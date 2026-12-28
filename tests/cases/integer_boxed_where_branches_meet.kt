import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.*

// Each 300 is an Int or a UInt until its branch meets the others.
fun asAny(c: Boolean, a: Long?): Any = if (c) (a ?: (300 ?: return 5)) else "none"
fun asAnyByte(c: Boolean, a: Byte?): Any = if (c) (a ?: (30 ?: return 5)) else "none"
fun asAnyUnsigned(c: Boolean, a: ULong?): Any = if (c) (a ?: (300u ?: return 5)) else "none"

// The result of a suspend function and an array's element are boxes.
suspend fun suspended(c: Boolean): ULong = if (c) { 300u ?: return 5uL } else 1uL
fun element(c: Boolean, a: ULong?): ULong {
    val array = Array<ULong>(2) { 0uL }
    array[0] = if (c) { 300u ?: return 1uL } else 1uL
    array[1] = a ?: (300u ?: return 1uL)
    return array[0] + array[1]
}

// A null from Java isn't a Number.
fun fromJava(c: Boolean): Number = if (c) AtomicReference<Long>().get() else (300 ?: return 5)

// The Long is never the value.
fun neverNull(x: Int): Comparable<*> = x ?: 2L

fun show(value: Any?) = println("$value ${value?.javaClass}")

fun main() {
    for (c in listOf(true, false)) {
        show(asAny(c, null))
        show(asAny(c, 7L))
        show(asAnyByte(c, null))
        show(asAnyUnsigned(c, null))
        show(element(c, null))
        show(element(c, 9uL))
        val call: suspend () -> ULong = { suspended(c) }
        call.startCoroutine(Continuation(EmptyCoroutineContext) { show(it.getOrThrow()) })
    }
    println(try { fromJava(true) } catch (e: NullPointerException) { "null" })
    show(neverNull(1))
}
