// Trees with a captured type or a Java function with a bound, which the new inference leaves to
// the older rules: their branches still know each other, and a number stays what it is.

fun <T> id(x: T): T = x
fun <T> maybe(x: T): T? = x
fun <T> none(): T? = null
class Box<T>(var v: T)
fun <T> unbox(x: Box<T>): T = x.v
fun <T, V> second(a: Box<T>, v: V): V = v

fun show(x: Any?) = println("$x ${x?.javaClass?.simpleName}")

fun numbers(on: Boolean, any: Box<*>, out: Box<out Any>) {
    show(J.number(if (on) id(1) else 2.5))
    show(second(any, if (on) id(1) else 2.5))
    show(second(any, if (on) id(1) else true))
    show(second(out, if (on) id(1) else "a"))
    show(second(any, if (on) id(1) else null))
    val number: Number = J.number(if (on) id(1) else java.math.BigDecimal(3))
    show(number)
    show(second(any, if (on) id(1) else 3L))
    show(second(any, maybe(1) ?: 3L))
}

fun empty(on: Boolean, lists: Box<out List<Int>>, any: Box<*>) {
    val a = if (on) unbox(lists) else emptyList()
    println(a.sum())
    val b = unbox(lists) ?: emptyList()
    println(b.sum())
    val c = when { on -> unbox(lists); a.size > 5 -> emptyList(); else -> emptyList() }
    println(c.sum())
    val d = try { emptyList() } catch (e: Exception) { unbox(lists) }
    println(d.sum())
    val e = if (on) none() else unbox(any)
    println(e)
}

fun elvises(on: Boolean, text: Box<out String?>, number: Box<out Int?>): String {
    val a = (unbox(text) ?: "a") ?: id("b")
    val b = (if (on) unbox(text) else "c") ?: id("d")
    val c = (if (on) unbox(number) ?: 1 else 2) ?: id(3)
    return a + b + (c + 1)
}

fun lenient(none: String?) {
    val a: J.G<String> = id(J.G(none))
    val b: Box<J.G<String>> = Box(J.G(none))
    val c: java.util.ArrayList<String> = id(java.util.ArrayList(setOf(none, "a")))
    println("${a.x} ${b.v.x} $c")
}

fun main() {
    for (on in listOf(true, false)) {
        numbers(on, Box("any"), Box("out"))
        empty(on, Box(listOf(1, 2)), Box("star"))
        println(elvises(on, Box(null), Box(null)))
        println(elvises(on, Box("t"), Box(7)))
    }
    lenient(null)
}
// FILE: J.java
public class J {
    public static <T extends Number> T number(T x) { return x; }
    public static class G<T> {
        public final T x;
        public G(T x) { this.x = x; }
    }
}
