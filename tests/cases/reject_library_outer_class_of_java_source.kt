// REJECT: type mismatch: inferred type is Int but String! was expected
// FILE: lib/p/Outer.java
package p;
public class Outer<A> {
    public A value;
    public class Inner { public void put(A a) { value = a; } }
}
// FILE: lib/p/Library.kt
package p

class Library
// FILE: Sub.java
import p.Outer;
public class Sub extends Outer<String> { public Inner read() { return new Inner(); } }
// FILE: Main.kt
fun main() {
    val sub = Sub()
    // The Inner of an Outer<String> takes a String. Ours took anything, and value.length threw then.
    sub.read().put(1)
    println(sub.value.length)
}
