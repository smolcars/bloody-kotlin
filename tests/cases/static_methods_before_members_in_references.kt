// CASE: a static method that takes the type of the call
import kotlin.math.abs
fun near(a: Int, b: Int): Boolean {
    val channels = listOf(Color::red, Color::green, Color::blue)
    return channels.all { channel -> abs(channel(a) - channel(b)) <= 2 }
}
fun main() { println(near(0x102030, 0x112131)); println(near(0x102030, 0x192131)); println(listOf(Color::red)[0](0x50000)) }
// FILE: lib/Color.java
public class Color {
    public float red() { return 1f; }
    public float green() { return 2f; }
    public static float red(long c) { return c + 0.5f; }
    public static int red(int c) { return c >> 16; }
    public static float green(long c) { return c + 0.25f; }
    public static int green(int c) { return (c >> 8) & 255; }
    public static int blue(int c) { return c & 255; }
    public static float blue(long c) { return c; }
}
// CASE: without an expected type
fun main() {
    val a = J::f
    println(a(1))
    println(listOf(J::g)[0](J()))
    val h = J::h
    println(h(3L))
}
// FILE: lib/J.java
public class J {
    public String f() { return "member f"; }
    public static String f(int i) { return "static f " + i; }
    public String g() { return "member g"; }
    public static String g(J j) { return "static g"; }
    public String h(int i) { return "member h " + i; }
    public static String h(long l) { return "static h " + l; }
}
// CASE: with an expected type
fun use(f: (Int) -> String) = f(5)
fun main() {
    val m: (J) -> String = J::f
    println(m(J()))
    val s: (Int) -> String = J::f
    println(s(2))
    val g: (J) -> String = J::g
    println(g(J()))
    println(use(J::f))
    val h: (J, Int) -> String = J::h
    println(h(J(), 4))
}
// FILE: lib/J.java
public class J {
    public String f() { return "member f"; }
    public static String f(int i) { return "static f " + i; }
    public String g() { return "member g"; }
    public static String g(J j) { return "static g"; }
    public String h(int i) { return "member h " + i; }
    public static String h(long l) { return "static h " + l; }
}
