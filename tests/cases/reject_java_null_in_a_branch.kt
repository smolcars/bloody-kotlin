// REJECT: type mismatch: inferred type is
// A Java function gives back the null that it is passed, also through the branch and the call around it.

fun <T> id(x: T): T = x
class Out<out T>(val value: T)

fun main() {
    val on = "".isEmpty()
    val none: String? = null
    val x: String = id(if (on) J.same(none) else "a")
    println(x.length)
    val n: Int = id(if (on) J.same(null) else 3)
    println(n)
    val o: Out<Int> = Out(J.same(null))
    println(o.value)
}
// FILE: J.java
public class J {
    public static <T> T same(T x) { return x; }
}
