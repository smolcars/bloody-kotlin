// A Java field that only its package sees gives way to its getter, and to an extension, in Kotlin subclasses elsewhere.
// FILE: a/Adapter.java
package a;
import java.util.*;
public class Adapter {
  final Map<Class<?>, Integer> types = new HashMap<>();
  int n = 1; int m = 2; int k = 3; int u = 4;
  public Adapter() { types.put(String.class, 3); }
  public Map<Class<?>, Integer> getTypes() { return types; }
  public int getN() { return n * 10; }
  public void setN(int x) { n = x; }
  public int getUrl() { return 5; }
  public int getURL() { return 6; }
}
// FILE: a/Paging.java
package a;
public class Paging<T> extends Adapter { }
// FILE: a/K.kt
package a
open class K { private val q = 2; fun own() = q }
val K.q: String get() = "ext q"
// FILE: b/Main.kt
package b
import a.*
val Adapter.m: String get() = "ext m"
val k = "top k"
class S : Paging<String>() {
    fun f() { for ((c, t) in types) println("$c ${t + 1}"); println("$n ${m.length} ${k.length} $u") }
    fun g() { n = 4; n += 3; n++; println(n); this.n = 5; println(this.n); super.n = 6; println(super.n); val h = { n + 1 }; println(h()) }
    inner class I { fun h() = n }
    val o = object { val u = "object u"; val s = object : Adapter() { val t = "$n $u" } }.s.t
    companion object { val u = "companion u" }
}
class O { val n = "outer"; val u = "outer u"; inner class T : Adapter() { fun f() = "$n ${this@O.n} $u" } }
class L : K() { fun f() = q }
fun main() {
    val s = S(); s.f(); s.g(); println("${s.I().h()} ${s.o} ${s.n} ${s.types.size} ${s.m}")
    println("${O().T().f()} ${L().f()}"); val a: S? = s; println(a?.n)
}
