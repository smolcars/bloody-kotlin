// REJECT: type mismatch: inferred type is String! but Int was expected
// FILE: p/Outer.java
package p;
public class Outer<A> {
    public A value;
    public class Inner { public A get() { return value; } }
}
// FILE: p/G.java
package p;
public class G<T> extends Outer<T> {
    // Inner's type argument is the T of G, not that of the method.
    public <T> Inner hidden(T other) { return new Inner(); }
}
// FILE: p/Main.kt
package p

fun main() {
    val g = G<String>()
    g.value = "text"
    val number: Int = g.hidden(1).get()
    println(number)
}
