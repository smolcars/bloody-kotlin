// A list of other elements isn't what the getter gives, though it is the same class for the JVM.
// REJECT: val cannot be reassigned
import l.J
fun main() { J().x = listOf(1) }
// FILE: lib/l/J.java
package l;
import java.util.List;
public class J { public List<String> getX() { return null; } public void setX(List<Integer> v) {} }
// FILE: lib/Lib.kt
package lib
class Lib
