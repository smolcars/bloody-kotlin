// REJECT: ambiguous call
// FILE: J.java
public class J {
    public String f(Integer x) { return "Integer"; }
    public String f(long x) { return "long"; }
}
// FILE: main.kt
// Neither is more specific for the literals of an if, as for one literal.
fun main() {
    val c = System.nanoTime() != 0L
    println(J().f(if (c) 1 else 2))
}
