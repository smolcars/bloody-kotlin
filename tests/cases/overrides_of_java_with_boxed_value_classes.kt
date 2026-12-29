// CASE: in the same module
open class A : j.U { override fun u(a: UInt, b: UInt) = "A $a $b" }
open class B : j.V() { override fun v(n: Int, a: UInt) = "B $n $a" }
class C : j.V()
class D : A() { override fun u(a: UInt, b: UInt) = "D " + super.u(b, a) }
class N : j.W { override fun w(a: UInt?) = "N $a"; override fun x(a: UInt, n: Int) = "N $a $n"; fun x(a: Int, n: Int) = "own $a $n" }
fun main() {
    println(A().u(1u, 2u)); println(B().v(1, 2u)); println(C().v(1, 2u)); println(D().u(1u, 2u))
    val u: j.U = D(); println(u.u(3u, 4u)); println(j.Calls.call(D(), 7u))
    val f = A()::u; println(f(5u, 6u)); val g = B::v; println(g(B(), 7, 8u)); with(D()) { println(u(9u, 1u)) }
    println(N().w(2u)); println(N().w(null)); println(N().x(3u, 4)); println(N().x(3, 4))
}
// FILE: j/U.java
package j;
public interface U { String u(kotlin.UInt a, kotlin.UInt b); }
// FILE: j/V.java
package j;
public class V { public String v(int n, kotlin.UInt a) { return n + " " + a; } }
// FILE: j/W.java
package j;
public interface W { String w(kotlin.UInt a); String x(kotlin.UInt a, int n); }
// FILE: j/Calls.java
package j;
public class Calls { public static String call(U u, kotlin.UInt a) { return u.u(a, a); } }
// CASE: of a library
import lib.*
class D : A() { override fun u(a: UInt, b: UInt) = "D " + super.u(b, a) }
fun main() { println(A().u(1u, 2u)); println(D().u(1u, 2u)); println(C().v(1, 2u)); val f = A()::u; println(f(5u, 6u)) }
// FILE: lib/lib/Lib.kt
package lib
open class A : j.U { override fun u(a: UInt, b: UInt) = "A $a $b" }
open class C : j.V() { override fun v(n: Int, a: UInt) = "C $n $a" }
// FILE: lib/j/U.java
package j;
public interface U { String u(kotlin.UInt a, kotlin.UInt b); }
// FILE: lib/j/V.java
package j;
public class V { public String v(int n, kotlin.UInt a) { return n + " " + a; } }
