// A setter that takes more than the getter gives is none if no superclass has it.
// REJECT: val cannot be reassigned
import l.D
fun main() { D().x = "a" }
// FILE: lib/l/D0.java
package l;
public class D0 { public Object getX() { return null; } }
// FILE: lib/l/D.java
package l;
public class D extends D0 { @Override public String getX() { return ""; } public void setX(Object v) {} }
// FILE: lib/Lib.kt
package lib
class Lib
