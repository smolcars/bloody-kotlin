// Java's default method that takes a box, or a type parameter that stands for one, stays beside a superclass's method that takes the primitive type, and the other way round: neither overrides the other.
import l.*
open class Primitive { open fun setX(v: Double) { println("Primitive $v") } }
open class Nullable { open fun setX(v: Double?) { println("Nullable $v") } }
open class Text { open fun setX(v: String) { println("Text $v") } }
class A : Java(), Box
class B : Primitive(), Box
class C : Java(), Generic<Double>
class D : Primitive(), Generic<Double>
class E : JavaBox(), Plain
class F : Nullable(), Plain
class G : Text(), Of<String>
open class Bounded<T : Double> { open fun setX(v: T) { println("Bounded $v") } }
class H : Bounded<Double>(), Box
class I : Java(), BoxOverAbstract
class J : Primitive(), BoxOverAbstract
class K : Java(), GenericOverAbstract<Double>
class L : Java(), BoxOverGeneric
class M : JavaBox(), PlainBesideGeneric
class N : Nullable(), PlainBesideGeneric
fun <T> call(g: Generic<T>, v: T) = g.setX(v)
fun main() {
    Use.box(A()); Use.box(B()); call(C(), 1.0); call(D(), 1.0); Use.plain(E()); Use.plain(F())
    A().setX(2.0); B().setX(2.0)
    val of: Of<String> = G()
    of.setX("a")
    Use.box(H()); Use.abstractBox(I()); Use.abstractBox(J()); I().setX(6.0)
    Use.of(K(), 5.0); Use.of(L(), 5.0)
    Use.of(M(), 7.0); Use.beside(M()); Use.of(N(), 7.0); Use.beside(N())
}
// FILE: lib/l/Java.java
package l;
public class Java { public void setX(double v) { System.out.println("Java " + v); } }
// FILE: lib/l/JavaBox.java
package l;
public class JavaBox { public void setX(Double v) { System.out.println("JavaBox " + v); } }
// FILE: lib/l/Box.java
package l;
public interface Box { default void setX(Double v) { System.out.println("Box " + v); } }
// FILE: lib/l/Plain.java
package l;
public interface Plain { default void setX(double v) { System.out.println("Plain " + v); } }
// FILE: lib/l/Generic.java
package l;
public interface Generic<T> { default void setX(T v) { System.out.println("Generic " + v); } }
// FILE: lib/l/Of.java
package l;
public interface Of<T> { void setX(T v); }
// FILE: lib/l/AbstractBox.java
package l;
public interface AbstractBox { void setX(Double v); }
// FILE: lib/l/BoxOverAbstract.java
package l;
public interface BoxOverAbstract extends AbstractBox { @Override default void setX(Double v) { System.out.println("BoxOverAbstract " + v); } }
// FILE: lib/l/GenericOverAbstract.java
package l;
public interface GenericOverAbstract<T> extends Of<T> { @Override default void setX(T v) { System.out.println("GenericOverAbstract " + v); } }
// FILE: lib/l/BoxOverGeneric.java
package l;
public interface BoxOverGeneric extends Of<Double> { @Override default void setX(Double v) { System.out.println("BoxOverGeneric " + v); } }
// FILE: lib/l/PlainBesideGeneric.java
package l;
public interface PlainBesideGeneric extends Of<Double> { default void setX(double v) { System.out.println("PlainBesideGeneric " + v); } }
// FILE: lib/l/Use.java
package l;
public class Use { public static void box(Box b) { b.setX(3.0); } public static void abstractBox(AbstractBox b) { b.setX(5.0); } public static <T> void of(Of<T> o, T v) { o.setX(v); } public static void beside(PlainBesideGeneric p) { p.setX(8.0); } public static void plain(Plain p) { p.setX(4.0); } }
// FILE: lib/Lib.kt
package lib
class Lib
