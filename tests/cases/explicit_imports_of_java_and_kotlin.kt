// FILE: lib/A.java
package j;
import java.util.List;
public class A {
    public static <E> String one(List<? extends E> l) { return "java one"; }
    public static <T> String two(T t) { return "java two"; }
    public static String three(Object o) { return "java three"; }
}
// FILE: lib/K.kt
package k
class F
fun one(l: List<F>) = "kotlin one"
fun two(f: F?) = "kotlin two"
// FILE: Own.kt
package own
fun three(f: k.F) = "own three"
// FILE: Main.kt
import j.A.one
import j.A.two
import j.A.three
import k.F
import k.one
import k.two
import own.three

fun main() {
    val l = listOf(F())
    val a: String = one(l)
    val b: String = two(F())
    val c: String = three(F())
    println(listOf(a, b, c, one(listOf("s")), two("s"), three("s")).joinToString())
}
