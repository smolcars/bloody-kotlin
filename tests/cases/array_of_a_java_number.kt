// The class of an array of what a Java function with a bound gives is that of the bound.

fun <T> pick(a: T, b: T): T = a

fun main() {
    val long = 7L
    val int = 5
    val a = arrayOf(J.number(pick(long, int)))
    println((a as Any).javaClass.simpleName)
    val numbers: Array<out Number> = a
    println(numbers[0])
    val b: Array<out Number> = arrayOf(J.number(pick(long, int)))
    println(b.size)
}
// FILE: J.java
public class J {
    public static <T extends Number> T number(T x) { return x; }
}
