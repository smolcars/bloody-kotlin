// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY JETBRAINS: Main.kt:2:20: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:4:20: warning: RETURN_VALUE_NOT_USED
// The methods of Java sources that take a class which isn't there.
// FILE: M.java
public class M {
    public static class C1 implements Comparable<Gone> { public int compareTo(Gone g) { return 1; } }
    public static class C2 { public int f(Gone g) { return 1; } }
    public static class C3 extends C1 {}
    public static abstract class C4 implements Comparable<Gone> {}
    public static class C5 {
        public int f(Gone g) { return 1; }
        public int g(int a, Gone g) { return 1; }
        public Gone h(String s) { return null; }
    }
}
// FILE: Main.kt
fun a(i: M.C1) { i.compareTo(null) }
fun b(i: M.C2) { i.f(null) }
fun c(i: M.C3) { i.compareTo(null) }
fun d(i: M.C1, n: () -> Nothing) { val r: Int = i.compareTo(n()) }
fun e(i: M.C4) { i.compareTo(null) }
// Extensions with their names.
fun M.C5.f(x: String?) = "ext"
fun M.C5.g(a: Any, x: String?) = "ext"
fun M.C5.h(a: Any?) = "ext"
fun f(i: M.C5, n: String?) = i.f("") + i.f(n) + i.g(1, "") + i.g("", null) + i.h(1)
fun g(i: M.C5) = i.f(null)
fun h(i: M.C5) = i.g(1, null)
fun k(i: M.C5) = i.h("")
