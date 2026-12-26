class G(private var id: Int) : r.Ident { override fun getId() = id * 10; override fun setId(v: Int) { id = v } }
class Cb(private val f: (String) -> String) : r.HasF { override fun getF() = { s: String -> "got " + f(s) } }
enum class E(private val code: Int) : r.HasCode { A(1), B(2); override fun getCode() = code * 100 }
val G.id get() = "extension"
val r.Beh.prot get() = "extension"
class Outer { var size = 5; inner class B : r.Beh() { fun go() { size = 2; size += 3; size++ } } }
class K : r.Sub() {
  fun own() { if (state == 40) state = 5; state += 2; state++; println("$state ${this.state} ${{ state }()} $items"); for (i in items) println(i) }
  fun parent() { super.state = 3; println(super.state) }
  fun on(b: r.Beh) { b.open = 7; println("${b.open} $open ${b.prot} $prot"); println(b.call("a") + call("b")) }
  inner class In { val seen = state; fun set() { state = 8; println(super@K.state) } }
}
open class P : r.Ident { private var id = 1; override fun getId() = id * 10; override fun setId(v: Int) { id = v } }
class Q : P() { fun go() { id = 5; println(id); this.id = 6; println(super.id) } }
fun main() {
  val g = G(4); g.id = 5; g.id += 1; g.id++; println(g.id)
  val n: G? = g; n?.id = 7; println(n?.id)
  with(G(4)) { id = 6; id += 1; println(id) }
  println(listOf(G(1)).map { it.id }); println(Cb { it }.f("x")); println(with(Cb { it }) { f("y") })
  println(E.A.code + E.valueOf("B").code)
  val o = Outer(); o.B().go(); println(o.size)
  val k = K(); k.own(); k.parent(); k.on(r.Beh()); println(k.In().seen); k.In().set(); k.state = 9; println(k.state)
  Q().go()
}
// FILE: r/Ident.java
package r; public interface Ident { int getId(); void setId(int i); }
// FILE: r/HasF.java
package r; public interface HasF { kotlin.jvm.functions.Function1<String, String> getF(); }
// FILE: r/HasCode.java
package r; public interface HasCode { int getCode(); }
// FILE: r/Beh.java
package r; public class Beh { int state = 40; final java.util.List<String> items = java.util.List.of("i"); int size = 1; protected int open = 1; protected int prot = 6;
  kotlin.jvm.functions.Function1<String, String> call = s -> s + 1; public kotlin.jvm.functions.Function1<String, String> getCall() { return s -> s + 2; }
  public final int getState() { return state; } public void setState(int s) { state = s * 10; } public java.util.List<String> getItems() { return items; }
  public int getOpen() { return open * 100; } public void setOpen(int o) { open = o + 1; } }
// FILE: r/Sub.java
package r; public class Sub extends Beh { }
