// A Java superclass that overrides a Kotlin property implements another interface's property of that name, whose accessors have other JVM types.
// FILE: lib/K.kt
package lib
interface G<T> { var foo: T; val bar: T }
interface B { val any: Any; val num: Number }
interface C : G<Int> { override var foo: Int; override val bar: Int }
// FILE: lib/GImpl.java
package lib;
public class GImpl implements G<Integer>, B {
  Integer f = 1;
  public Integer getFoo() { return f; }
  public void setFoo(Integer x) { f = x; }
  public Integer getBar() { return 7; }
  public String getAny() { return "any"; }
  public Double getNum() { return 1.5; }
}
// FILE: Main.kt
import lib.*
interface S { var foo: Int; val bar: Int; val any: CharSequence; val num: Double }
interface T<X> { val bar: X; val any: Any }
interface U { val foo: Any; val num: Any }
class D : S, GImpl()
open class M : GImpl()
open class E : M(), U
class F : E(), T<Int> { override val num: Double get() = 2.5 }
class H : C, GImpl()
fun main() {
    val d = D(); val s: S = d
    s.foo += 4; println("${s.foo} ${s.bar} ${s.any} ${s.num}")
    d.foo = 9; println("${d.foo + d.bar} ${d.num + 1} ${d.any.length}")
    val g: G<Int> = d; g.foo = 3; println("${g.foo} ${s.foo}")
    val f = F(); val u: U = f; val t: T<Int> = f
    println("${u.foo} ${u.num} ${t.bar + 1} ${t.any} ${(f as B).num}")
    val c: C = H(); c.foo += 5; println("${c.foo} ${c.bar}")
}
