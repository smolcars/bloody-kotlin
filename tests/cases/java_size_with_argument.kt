// A Java map's or CharSequence's own size(int) and length(int) are members to call,
// though size() and length() are the properties size and length.
// FILE: Sized.java
import java.util.*;
public class Sized extends AbstractMap<String, Integer> {
    public Set<Map.Entry<String, Integer>> entrySet() { return Map.of("k", 1).entrySet(); }
    public int size(int x) { return x; }
    public String values(String s) { return "values " + s; }
}
// FILE: Text.java
public class Text implements CharSequence {
    public int length() { return 2; }
    public int length(int k) { return k; }
    public char charAt(int i) { return 'q'; }
    public CharSequence subSequence(int a, int b) { return this; }
}
// FILE: Main.kt
class Mine : Sized() { fun f() = size(6) + size }

fun main() {
    val m = Sized(); println(m.size(5) + m.size); println(m.values("a")); with(m) { println(size(4)) }
    val s = Text(); println(s.length(8) + s.length); with(s) { println(length(9) + length) }
    println(Mine().f())
}
