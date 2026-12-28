import java.util.concurrent.atomic.AtomicReference

// The literal is an Int in its own elvis and a Long beside the Java value.
fun number(c: Boolean, x: AtomicReference<Long>): Number = if (c) x.get() else (300 ?: return 5)
fun maybe(c: Boolean, x: AtomicReference<Long>): Number? = if (c) x.get() else (300 ?: return 5)
fun chosen(c: Int, x: AtomicReference<Long>): Number = when (c) { 0 -> x.get(); 1 -> 300 ?: return 5; else -> 7L }
fun tried(x: AtomicReference<Long>): Number = try { x.get() ?: throw Exception() } catch (e: Exception) { 300 ?: return 5 }

fun show(value: () -> Any?) = println(try { val v = value(); "$v ${v?.javaClass}" } catch (e: NullPointerException) { "null" })

fun main() {
    for (x in listOf(AtomicReference(7L), AtomicReference<Long>())) {
        for (c in listOf(true, false)) {
            show { number(c, x) }
            show { maybe(c, x) }
        }
        for (c in 0..2) show { chosen(c, x) }
        show { tried(x) }
    }
}
