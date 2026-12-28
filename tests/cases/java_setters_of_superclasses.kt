// The setter of a Java property is the first one that takes its type, those of the class before those it inherits. One that takes more counts only if it is the setter in a superclass.
import l.*
class K : A() { override fun setX(v: Double?) { println("K $v"); super.setX(v) } }
class Text : F() { override fun setX(v: Any?) { println("Text $v") } }
open class M : Named() { override fun setName(v: String?) { println("M $v") } }
class N : M() { override fun getName(): String = ""; override fun setName(v: String?) { println("N $v") } }
class Own : Self() { override fun getX(): String = "own"; override fun setX(v: Any?): Own { println("Own $v"); return this } }
class Str : Gen<String>() { override fun getX(): String = "str"; override fun setX(v: String?) { println("Str $v") } }
class Listed : I, C0()
class Arrays : ArrayOf() { fun setAll(v: Array<out String>) { println("Arrays " + v.size) } }
class Many : ListOf() { fun setAll(v: List<String>) { println("Many $v") } }
fun main() {
    B().x = 2.0; C().x = 2.0; A().x = 2.0
    D().x = "a"; E().x = "b"; F().x = "c"; G().x = "d"; H().x = "e"
    K().x = 3.0; Text().x = "f"
    with(D()) { x = "g" }
    // Two overrides, setters that return their class, an interface beside a superclass that inherits the setter, and a generic superclass
    M().name = "h"; N().name = "i"; Self2().x = "j"; Own().x = "k"; Beside().x = 4.0
    Many().all = listOf("n")
    // A Kotlin class's supertypes in the order in which it lists them, a protected setter beside a public one, and one that an interface has too
    Listed().x = 6.0; Public().x = 7.0; Both().x = 8.0; Arrays().all = arrayOf("o")
    GenInt().x = 5; GenString().x = "l"; Str().x = "m"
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
// FILE: lib/l/Named.java
package l;
public class Named { public String getName() { return ""; } public void setName(String v) { System.out.println("Named"); } }
// FILE: lib/l/Self.java
package l;
public class Self { public Object getX() { return null; } public Self setX(Object v) { System.out.println("Self"); return this; } }
// FILE: lib/l/Self2.java
package l;
public class Self2 extends Self { @Override public String getX() { return ""; } @Override public Self2 setX(Object v) { System.out.println("Self2"); return this; } }
// FILE: lib/l/C1.java
package l;
public class C1 extends C0 { }
// FILE: lib/l/I.java
package l;
public interface I { default void setX(Double v) { System.out.println("I"); } }
// FILE: lib/l/Beside.java
package l;
public class Beside extends C1 implements I { }
// FILE: lib/l/Hidden.java
package l;
public class Hidden { public double getX() { return 0; } protected void setX(Double v) { System.out.println("Hidden"); } }
// FILE: lib/l/Primitive.java
package l;
public interface Primitive { default void setX(double v) { System.out.println("Primitive"); } }
// FILE: lib/l/Public.java
package l;
public class Public extends Hidden implements Primitive { }
// FILE: lib/l/Two.java
package l;
public class Two { public double getX() { return 0; } public void setX(Double v) { System.out.println("Two box"); } public void setX(double v) { System.out.println("Two primitive"); } }
// FILE: lib/l/Two1.java
package l;
public class Two1 extends Two { }
// FILE: lib/l/Both.java
package l;
public class Both extends Two1 implements I { }
// FILE: lib/l/ArrayOf.java
package l;
public class ArrayOf { public String[] getAll() { return null; } }
// FILE: lib/l/ListOf.java
package l;
public class ListOf { public java.util.List<String> getAll() { return null; } }
// FILE: lib/l/Gen.java
package l;
public class Gen<T> { public T getX() { return null; } public void setX(T v) { System.out.println("Gen"); } }
// FILE: lib/l/GenInt.java
package l;
public class GenInt extends Gen<Integer> { public void setX(int v) { System.out.println("GenInt"); } }
// FILE: lib/l/GenString.java
package l;
public class GenString extends Gen<String> { @Override public void setX(String v) { System.out.println("GenString"); } }
// FILE: lib/Lib.kt
package lib
class Lib
