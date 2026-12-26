// A Java value that is null on one side of an || and not on the other is still a Java value.
// FILE: J.java
public class J {
    public static J make(String s) { return s == null ? null : new J(); }
    public String extra(String k) { return k; }
    public J add(String s) { System.out.println("add " + s); return this; }
}
// FILE: Main.kt
fun resolve(j: J): String? = null
fun clean(s: String?): String? = s
fun flag() = true

fun a(u: Boolean, s: String?) {
    val j = J.make(s)
    if (u && (j == null || resolve(j) == null) && flag()) {
        val f = clean(j?.extra("k"))
        if (f != null && flag()) {
            if (flag()) j.add(f)
            j.add("two")
        }
    }
}
fun b(s: String?) {
    val j = J.make(s)
    if (j == null || resolve(j) == null) j.add("b")
}
fun c(s: String?) {
    val j = J.make(s)
    j?.extra("x")
    j.add("c")
}
fun d(s: String?) {
    val j = J.make(s)
    val f = clean(j?.extra("k"))
    if (f != null) j.add("d")
}
fun e(s: String?) {
    val j = J.make(s)
    if (j == null) println("null")
    j.add("e")
}
fun f(s: String?) {
    val j = J.make(s)
    if (j != null && resolve(j) != null) return
    j.add("f")
}
fun g(s: String?) {
    val j = J.make(s)
    when { j == null || resolve(j) == null -> j.add("g") }
}
fun h(s: String?) {
    val j = J.make(s)
    if ((j != null && flag()) || (j != null && !flag())) { val k = j; k.add("h"); take(k) }
}
fun take(j: J) = println("take")
fun i(s: String?, x: Any?) {
    val y = if (x is String?) x else null
    val j = J.make(y)
    if (j === null || j.extra("q") == "q") println(j.extra("i"))
}
fun main() { f("x"); g("x"); h("x"); i("x", "y"); a(true, "x"); b("x"); c("x"); d("x"); e("x") }
