// A setter that doesn't take all that the getter gives is none, though it is the setter in the superclass.
// REJECT: val cannot be reassigned
import l.Q
class L : Q() { override fun getY(): Int? = null }
fun main() { L().y = null }
// FILE: lib/l/Q.java
package l;
public class Q { public Integer getY() { return 1; } public void setY(int v) {} }
// FILE: lib/Lib.kt
package lib
class Lib
