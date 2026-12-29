// NAMES:
// The methods of Java sources that take a class which isn't there.
// FILE: M.java
public class M {
    public static class C1 implements Comparable<Gone> { public int compareTo(Gone g) { return 1; } }
    public static class C2 { public int f(Gone g) { return 1; } }
    public static class C3 extends C1 {}
}
// FILE: Main.kt
fun a(i: M.C1) { i.compareTo(null) }
fun b(i: M.C2) { i.f(null) }
fun c(i: M.C3) { i.compareTo(null) }
