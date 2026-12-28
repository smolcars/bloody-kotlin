// Java's int and long are different types, unlike int and Integer.
// REJECT: val cannot be reassigned
import l.J
fun main() { J().c = 2 }
// FILE: lib/l/J.java
package l;
public class J { public int getC() { return 1; } public void setC(long v) {} public void setC(Long v) {} }
// FILE: lib/Lib.kt
package lib
class Lib
