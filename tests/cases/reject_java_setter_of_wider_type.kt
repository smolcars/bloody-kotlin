// The getter gives the property its type, also with a setter in the same class that takes any object.
// REJECT: Int but String
import l.D
fun main() { D().x = 1 }
// FILE: lib/l/D0.java
package l;
public class D0 { public Object getX() { return null; } public void setX(Object v) {} }
// FILE: lib/l/D.java
package l;
public class D extends D0 { @Override public String getX() { return ""; } @Override public void setX(Object v) {} }
// FILE: lib/Lib.kt
package lib
class Lib
