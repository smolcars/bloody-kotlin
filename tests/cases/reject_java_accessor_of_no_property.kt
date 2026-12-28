// REJECT: inherited platform declarations clash
// A Java class's getter that overrides no property clashes with an interface's of its signature.
// FILE: J.java
public class J {
    public Integer getFoo() { return 1; }
}
// FILE: Main.kt
interface C { val foo: Int? get() = 1 }
class Both : C, J()
fun main() {}
