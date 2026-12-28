// REJECT: inherited platform declarations clash
// A Java class that overrides only the getter of a var doesn't override the property, nor another interface's.
// FILE: J.java
public class J extends K {
    @Override public String getE() { return "J"; }
    @Override public void setE(String s) {}
}
// FILE: J2.java
public class J2 extends J {
    @Override public String getE() { return "J2"; }
}
// FILE: Main.kt
open class K { open var e = "1" }
interface I { var e: String }
class D : J2(), I

fun main() { println(D().e) }
