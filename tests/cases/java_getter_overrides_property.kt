// A Java class's getter that overrides a Kotlin property gives the property its own, more specific type.
// FILE: lib/Sup.kt
package lib
interface Sup { val writable: Number; var rw: CharSequence; val list: Collection<Any>; val n: String?; val isOn: Boolean }
interface Gen<T> { val v: T }
abstract class Base<T> { abstract val item: T; open val other: Any get() = "o" }
interface Num { val n: Number; val s: CharSequence }
// FILE: lib/Hp.java
package lib;
import java.util.*;
public class Hp implements Sup {
  public Long getWritable() { return 5L; }
  private CharSequence c = "c";
  public String getRw() { return c.toString(); }
  public void setRw(CharSequence s) { c = s; }
  public List<Object> getList() { return new ArrayList<>(Arrays.asList("a", 2)); }
  public String getN() { return "nn"; }
  public boolean isOn() { return true; }
}
// FILE: lib/Hr.java
package lib;
public class Hr extends Hp { public String getRw() { return "r" + super.getRw(); } }
// FILE: lib/Jb.java
package lib;
public class Jb extends Base<CharSequence> { public String getItem() { return "item"; } public Integer getOther() { return 3; } }
// FILE: lib/Jg.java
package lib;
public class Jg<E extends CharSequence> implements Gen<CharSequence> { E e; public Jg(E e) { this.e = e; } public E getV() { return e; } }
// FILE: lib/Plain.java
package lib;
public abstract class Plain { public Long getWritable() { return 8L; } public String getS() { return "plain"; } public Integer getN() { return 6; } }
// FILE: lib/Joined.java
package lib;
public class Joined extends Plain implements Num { }
// FILE: Ji.java
public interface Ji extends lib.Num { Integer getN(); String getS(); default String extra() { return "extra"; } }
// FILE: Jd.java
public interface Jd extends lib.Num { default Integer getN() { return 7; } }
// FILE: Main.kt
import lib.*
class K : Hp() { val db: Long get() = writable; fun f() { rw = "sb"; println(rw.length); rw += "d"; println(rw.uppercase()) } }
class J : Jb() { val i: String get() = item; val o: Int get() = other; override val other: Int get() = super.other + 1 }
class L : Hp() { override var rw: String = "l"; override val writable: Long get() = super.writable + 1; override val n: String get() = "x" }
class M(override val n: Int, override val s: String) : Ji
class D(j: Ji) : Ji by j
class E(j: Jd) : Jd by j
abstract class Q : Ji { fun t(): Int = n + 1; fun u() = s.uppercase() }
fun <T : Ji> bound(t: T) = t.n + 1
fun over(n: Number) = "Number $n"
fun over(n: Int) = "Int $n"

fun main() {
    println(K().db); K().f(); val h = Hp(); h.rw = "x"; println(h.rw.uppercase()); println(h.list[1]); println(h.n?.length)
    println(J().i.uppercase() + J().o.inc()); val b: Base<CharSequence> = J(); println("${b.item} ${b.other}")
    val l = L(); l.rw = "m"; println(l.rw.uppercase()); println(l.writable + 1); println(l.n.length)
    val s: Sup = l; s.rw = "z"; println("${s.rw} ${s.writable} ${s.list.size} ${l.isOn}")
    println(Hp::writable.get(l) + 1); println(Hp::rw.get(l).length); Hp::rw.set(l, "w"); println(l::rw.get().length)
    try { s.rw = StringBuilder("sb"); println(s.rw) } catch (e: ClassCastException) { println("a StringBuilder is no String") }
    val o: Any = l; if (o is Hp) println(o.writable + 2L)
    h.apply { rw = "in"; println(rw.uppercase()) }; println(object : Hp() { fun g() = writable + 1L }.g())
    println(Hr().rw.uppercase()); println(Jg(StringBuilder("y")).v.append("z")); println(object : Jg<String>("abc") { val u get() = v.uppercase() }.u)
    println("${Joined().s.uppercase()} ${Joined().n + 1}")
    val m = M(4, "k"); println("${bound(m)} ${over(m.n)} ${over((m as Ji).n)} ${over((m as Num).n)}")
    val d = D(m); println("${over(d.n)} ${d.s.uppercase()} ${(d as Num).n} ${(d as Ji).s.length} ${d.extra()}")
    val e = E(object : Jd { override val n: Int get() = 1; override val s: CharSequence get() = "e" }); println("${over(e.n)} ${(e as Num).n} ${e.s}")
    println(object : Q() { override val n = 1; override val s = "q" }.run { "${t()} ${u()}" })
}
