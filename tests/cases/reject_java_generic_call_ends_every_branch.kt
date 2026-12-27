// REJECT: cannot infer type for type parameter 'V'
// FILE: Fails.java
public class Fails {
    public static <V> V fail() { throw new IllegalStateException("failed"); }
}
// FILE: Main.kt
fun main() {
    try { Fails.fail() } catch (e: IllegalStateException) { Fails.fail() }
}
