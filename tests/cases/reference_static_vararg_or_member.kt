// J::f of a static vararg f beside a member f without parameters, whose receiver would be the array.
// FILE: J.java
public class J {
    public static String f(String... xs) { return "static " + xs.length; }
    public String f() { return "member"; }
    public static String g(Object... xs) { return "any " + xs.length; }
    public static String g(String[] xs) { return "array " + xs.length; }
    public String g() { return "member"; }
}
// FILE: Main.kt
fun main() {
    val f: (Array<String>) -> String = J::f
    println(f(arrayOf("a", "b")))
    val g: (Array<String>) -> String = J::g
    println(g(arrayOf("a", "b")))
    val m: (J) -> String = J::f
    println(m(J()))
}
