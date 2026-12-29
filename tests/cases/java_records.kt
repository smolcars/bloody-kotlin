// The constructors and components of records in Java sources
// FILE: R.java
import java.util.*;
public class R {
    public record Rec(String name, int... all) { public Rec { if (name == null) name = "none"; } public static Rec empty() { return new Rec(null); } }
    public record Plain(String a, Object... rest) { }
    public record Own(String a, String... rest) { public Own(String a, String... rest) { this.a = a + "!"; this.rest = rest; } public String a() { return a + "?"; } }
    public record Box<T extends Comparable<T>>(T value, List<? extends T> more) implements Comparable<Box<T>> { public int compareTo(Box<T> o) { return value.compareTo(o.value); } }
    public record Point(int x, String y, List<String> l) { }
}
// CASE: values for the last component
// FILE: Main.kt
fun main() {
    println(R.Rec("r", 1, 2).all().sum())
    println(R.Rec("r", *intArrayOf(4)).all.size)
    println(R.Rec(null).name())
    println(R.Rec.empty().name)
    println(R.Plain("p", 1, "2").rest().size)
    println(R.Plain("p").rest.size)
    println(R.Own("o", "x", "y").a())
    println(R.Own("o", "x").rest.joinToString())
    println(R.Box(1, listOf(2)) < R.Box(2, listOf()))
    println(R.Box("s", listOf("t")).more()[0].length)
    println(listOf("q").map { R.Plain(it) }.single().a.length)
}
// CASE: named arguments
// FILE: Main.kt
fun main() {
    val p = R.Point(y = "a", x = 3, l = listOf("b"))
    println(p)
    println(R.Point(1, l = listOf(), y = "c").x)
    println(R.Plain(a = "p", rest = arrayOf(1, 2)).rest.size)
}
// CASE: named arguments of a constructor that the record declares
// NAMES:
// FILE: Main.kt
fun main() {
    R.Rec(name = "a")
    R.Own(a = "a")
    R.Own("a", rest = arrayOf("b"))
    R.Point(z = 1)
    R.Plain("a", 1).a(p = 1)
}
// CASE: names of the parameters of a method in Java
// NAMES:
// ONLY JETBRAINS: Main.kt:15:13: ARGUMENT_TYPE_MISMATCH
// FILE: J.java
public class J { public J(int a) {} public static int f(int a) { return a; } public int g(int a, int b) { return a; } }
// FILE: Main.kt
class K : J(a = 1) { override fun g(x: Int, y: Int) = x }
fun main() {
    J.f(a = 1)
    J.f(zz = 1)
    J.f(
        a = 1
    )
    J(a = 1).g(a = 1, b = 2)
    J(1).g(1, b = 2)
    J(1).g(1, c = 2)
    J(1).g(a = 1, a = 2)
    K().g(a = 1, y = 2)
    with(J(1)) { g(a = 1, b = 2) }
    J.f(a = "x")
}
