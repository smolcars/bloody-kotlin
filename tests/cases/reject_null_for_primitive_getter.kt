// The getter gives the property its type, though the setter takes a box.
// REJECT: Nothing? but Double was expected
import l.J
fun main() { J().a = null }
// FILE: lib/l/J.java
package l;
public class J { public double getA() { return 1; } public void setA(Double v) {} }
// FILE: lib/Lib.kt
package lib
class Lib
