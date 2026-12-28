// A null passed for a reified type parameter is a Nothing?, whose class is Void, and what a
// call gives back from Java isn't checked for null where the call itself isn't Java's.

inline fun <reified T> kept(value: T): T {
    println(T::class.java.simpleName)
    return value
}
fun take(a: Int, b: String?) = println("$a $b")
fun <T> id(x: T): T = x

fun first(): String = runCatching { J.none() }.getOrDefault("x")
fun second(a: String): String = runCatching { J.same(a) }.getOrDefault("$a $a")

fun main() {
    take(1, kept(null))
    val a: String? = kept(null)
    val b: String? = id(kept(null))
    println("$a $b")
    println(first())
    println(second("b"))
    val name: String? = "n"
    println(arrayOf(5, name, arrayOf("a")).javaClass.simpleName)
}
// FILE: J.java
public class J {
    public static <T> T same(T x) { return x; }
    public static String none() { return null; }
}
