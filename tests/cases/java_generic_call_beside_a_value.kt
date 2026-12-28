// FILE: J.java
public class J {
    public static <T> T nil() { return null; }
    public static <T extends Number> T number() { return null; }
}
// FILE: Main.kt
// The T of a Java method is a String! for a String?, so its value is checked for null, but
// not where it is an intersection.
fun t(n: String, f: () -> Unit) { try { f() } catch (e: Throwable) { println("$n $e") } }
fun branch(c: Boolean) { val x = if (c) J.nil() else "s"; println(x) }
fun attempt() { val x: String = try { J.nil() } catch (e: IllegalStateException) { "s" }; println(x) }
fun alone() { val x: String = J.nil(); println(x) }
fun met(c: Boolean) { val x = if (c) J.number() else "s"; println(x) }
fun elvis(c: Boolean) { val x = (if (c) null else "s") ?: J.nil(); println(x) }
fun main() {
    t("branch") { branch(true) }; t("attempt") { attempt() }; t("alone") { alone() }; t("met") { met(true) }; t("elvis") { elvis(true) }
}
