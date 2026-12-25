import kotlin.coroutines.*
class Impl : r.Rd() { override fun go() { val d = object : r.Rd.Del() { override fun open() { val c: List<String>? = mCb; mD = "x"; println(c); println(mD) } }; d.open() } }
fun main() { Impl().go(); K().direct(); K().lambdas(); println(K().obj()); K().In().go(); K.Nest().go(K()); K.go(K()); K2().go2(); println(inst + pub + prop); start { K().sus() } }
var inst = 100; var pub = 200; var prop = 300
fun call(f: () -> Unit) = f()
inline fun inl(f: () -> Unit) = f()
fun start(f: suspend () -> Any?) = f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it) })
open class K : r.Mid() {
  fun direct() { inst = 5; inst += 2; inst++; stat = 6; stat *= 2; stat--; pub = 4; prop = 8; prop += 1; println("$inst ${super.inst} $stat $pub $prop"); super.inst = 1; super.inst++; println(inst); inl { println(inst--) } }
  fun lambdas() {
    call { println(inst); inst = 5; inst += 2; println(inst++); println(++inst); println("$inst $final_"); wide = 7; wide += 1; wide++; println(wide); text += "x"; println(this.text); arr[0] += 4; println(arr[0]) }
    call { stat = 3; stat += 2; println(stat++); println(stat); println(CONST); println(method(2)); println(smethod(1)); prop = 5; prop += 2; println(prop); println(super.inst); super.inst += 3; println(super@K.inst) }
    call { inl { println(inst); inst = 8; stat++; println(stat) }; viaInline { println(it) }; val ref = ::inst; ref.set(4); println(ref.get()); println(this::text.get()) }
  }
  fun obj() = object { val seen = inst; override fun toString(): String { inst *= 2; stat -= 1; this@K.wide--; return "$seen $inst $stat $wide ${method(1)}" } }.toString()
  inner class In { fun go() { println(inst); this@K.inst = 9; println(super@K.inst); text = "in"; println(text) } }
  class Nest { fun go(k: K) { k.inst -= 3; println(k.inst); println(stat); println(k.method(3)) } }
  companion object { fun go(k: K) { k.inst = 13; println(k.inst); stat = 77; println(stat) } }
  suspend fun sus(): Int { val f: suspend () -> Unit = { inst = 6; println(inst) }; f(); return inst }
}
class K2 : K() { fun go2() = call { println(inst); inst = 8; println(super.inst); println(super.method(1)) } }
// FILE: r/Rd.java
package r; public abstract class Rd { @Deprecated protected java.util.List<String> mCb; @Deprecated protected volatile String mD; public abstract void go(); public static abstract class Del { public abstract void open(); } }
// FILE: r/J.java
package r; public class J { protected int inst = 1; protected static int stat = 2; public static int pub = 3; protected long wide = 3; protected String text = "s"; protected static final String CONST = "k"; protected int[] arr = {1, 2}; protected final int final_ = 9;
  protected int method(int a) { return a + inst; } protected static int smethod(int a) { return a + 100; } private int p = 7; protected int getProp() { return p; } protected void setProp(int v) { p = v; } }
// FILE: r/Mid.kt
package r
abstract class Mid : J() { protected inline fun viaInline(g: (Int) -> Unit) { g(inst); inst++; stat += 2; g(stat); g(method(1)) } }
