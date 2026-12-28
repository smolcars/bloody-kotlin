// The first setter is the property's, though the code can only see the second one.
// REJECT: the setter is protected
import l.P
fun main() { P().x = 2.0 }
// FILE: lib/l/P.java
package l;
public class P { public double getX() { return 0; } protected void setX(Double v) {} public void setX(double v) {} }
// FILE: lib/Lib.kt
package lib
class Lib
