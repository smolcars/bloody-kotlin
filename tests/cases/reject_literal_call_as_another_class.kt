// REJECT: mismatch
// `id(1)` is no String, whoever solves the call around it.

class Box<T>(var v: T)
fun <T> id(x: T): T = x
operator fun <T> Box<T>.plus(o: T): Box<T> = Box(o)
fun <T> put(a: Box<T>, b: T) { a.v = b }

fun main() {
    val on = "".isEmpty()
    Box("q") + (if (on) id(1) else "a")
    put(Box("q"), if (on) id(1) else "a")
    val x: String = J.same(if (on) id(1) else "b")
    println(x)
}
// FILE: J.java
public class J {
    public static <T> T same(T x) { return x; }
}
