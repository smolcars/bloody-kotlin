// The setter of a Java property is the first one that takes its type, those of the class before those it inherits. One that takes more counts only if it is the setter in a superclass.
import l.*
class K : A() { override fun setX(v: Double?) { println("K $v"); super.setX(v) } }
class Text : F() { override fun setX(v: Any?) { println("Text $v") } }
fun main() {
    B().x = 2.0; C().x = 2.0; A().x = 2.0
    D().x = "a"; E().x = "b"; F().x = "c"; G().x = "d"; H().x = "e"
    K().x = 3.0; Text().x = "f"
    with(D()) { x = "g" }
}
// FILE: lib/l/A.java
package l;
public class A { public double getX() { return 0; } public void setX(Double v) { System.out.println("A"); } }
// FILE: lib/l/B.java
package l;
public class B extends A { public void setX(double v) { System.out.println("B"); } }
// FILE: lib/l/C.java
package l;
public class C extends C0 { public void setX(Double v) { System.out.println("C"); } }
// FILE: lib/l/C0.java
package l;
public class C0 { public double getX() { return 0; } public void setX(double v) { System.out.println("C0"); } }
// FILE: lib/l/D0.java
package l;
public class D0 { public Object getX() { return null; } }
// FILE: lib/l/D.java
package l;
public class D extends D0 { @Override public String getX() { return ""; } public void setX(Object v) { System.out.println("D Object"); } public void setX(String v) { System.out.println("D String"); } }
// FILE: lib/l/E0.java
package l;
public class E0 { public Object getX() { return null; } public void setX(Object v) { System.out.println("E0"); } }
// FILE: lib/l/E.java
package l;
public class E extends E0 { @Override public String getX() { return ""; } public void setX(String v) { System.out.println("E"); } }
// FILE: lib/l/F.java
package l;
public class F extends E0 { @Override public String getX() { return ""; } }
// FILE: lib/l/G.java
package l;
public class G extends E0 { @Override public String getX() { return ""; } @Override public void setX(Object v) { System.out.println("G Object"); } public void setX(String v) { System.out.println("G String"); } }
// FILE: lib/l/H.java
package l;
public class H extends F { }
// FILE: lib/Lib.kt
package lib
class Lib
