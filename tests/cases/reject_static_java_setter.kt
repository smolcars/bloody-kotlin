// REJECT: val cannot be reassigned
// A static setFoo isn't the setter of getFoo's property.
import l.J

fun main() { J().foo = "b" }
// FILE: l/J.java
package l;
public class J { public String getFoo() { return "a"; } public static void setFoo(String s) {} }
