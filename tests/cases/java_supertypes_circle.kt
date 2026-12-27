// Java classes that extend member types of each other that don't exist. Looking
// for one asks for the supertypes of the other.
// MESSAGES:
// FILE: Main.kt
import p.Left
import p.Right
import p.Star

fun main() {
    println(A())
    println(Alone())
    println(One())
    println(Outer.Inner())
    val star: Star? = null
    val every: Every? = null
    val left: Left? = null
    val right: Right? = null
    println(star == null && every == null && left == null && right == null)
}
// FILE: A.java
public class A extends B.N {}
// FILE: B.java
public class B extends A.M {}
// FILE: Alone.java
public class Alone extends Alone.N {}
// FILE: One.java
public class One extends Two.N {}
// FILE: Two.java
public class Two extends Three.N {}
// FILE: Three.java
public class Three extends One.N {}
// FILE: p/Star.java
package p;
import q.Other.*;
public class Star extends N {}
// FILE: q/Other.java
package q;
import p.Star.*;
public class Other extends M {}
// FILE: Outer.java
public class Outer { public static class Inner extends Sub.N {} }
// FILE: Sub.java
public class Sub extends Outer.Inner {}
// FILE: Every.java
public interface Every extends Any1.N, Any1.O, Any2.N {}
// FILE: Any1.java
public interface Any1 extends Every.N, Any2.O, Every.O {}
// FILE: Any2.java
public interface Any2 extends Every.N, Any1.P, Any2.Q {}
// FILE: p/Base.java
package p;
public class Base<T> { public class Inner {} }
// FILE: p/Left.java
package p;
import p.Base.Inner;
import p.Right.RightPart;
public class Left extends RightPart { public class LeftPart extends Base<Inner> {} }
// FILE: p/Right.java
package p;
import p.Base.Inner;
import p.Left.LeftPart;
public class Right extends LeftPart { public class RightPart extends Base<Inner> {} }
