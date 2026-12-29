// FILE: lib/I.java
public interface I {
    <T> T get(int i);
    <T> T same(T value);
    <T> java.util.List<T> list(int i);
    String s();
}
// FILE: lib/Base.java
public class Base {
    public <T> T get(int i) { return null; }
    public <T> T same(T value) { return value; }
}
// FILE: lib/D.kt
class D(i: I) : I by i
class E : Base()
open class F(i: I) : I by i { override fun <T> same(value: T): T = value }
fun <T> D.first(): T = get(0)
fun <T> I.other() = get<T>(0)
class None : I {
    override fun <T> get(i: Int): T = null as T
    override fun <T> same(value: T): T = value
    override fun <T> list(i: Int): MutableList<T> = arrayListOf(null as T)
    override fun s(): String? = null
}
// CASE: a nullable variable stays nullable
// NAMES:
// FILE: Main.kt
class Held { var text: String? = null }
var top: String? = null
fun assigned(d: D) { var p: String? = null; p = d.get(1); println(p.length) }
fun declared(d: D) { val p: String? = d.get(1); println(p.length) }
fun later(d: D) { val p: String?; p = d.get(1); println(p.length) }
fun written(d: D) { var p: String? = null; p = d.get<String?>(1); println(p.length) }
fun passed(d: D) { var p: String? = null; p = d.same(null); println(p.length) }
fun branch(d: D, b: Boolean) { var p: String?; p = if (b) d.get(1) else ""; println(p.length) }
fun chosen(d: D, b: Boolean) { var p: String?; p = when { b -> d.get(1); else -> "" }; println(p.length) }
fun tried(d: D) { var p: String?; p = try { d.get(1) } catch (e: Exception) { "" }; println(p.length) }
fun wide(d: D) { var p: Any?; p = d.get(1); println(p.hashCode() + p.toString().length); val q: Any = p }
fun number(d: D) { var p: Int?; p = d.get(1); println(p + 1) }
fun <T> variable(d: D, s: T) { var p: T? = s; p = d.get(1); val q: Any = p }
fun list(d: D) { var p: List<String?>; p = d.list(1); println(p[0].length) }
fun property(d: D) { val h = Held(); h.text = d.get(1); println(h.text.length); top = d.get(1); println(top.length) }
fun added(d: D) { var p: String? = null; p += d.get(1); println(p.length); var q: String? = null; q = q + d.get<String?>(1); println(q.length) }
fun extended(d: D) { var p: String? = null; p = d.first(); println(p.length); p = d.other(); println(p.length) }
fun more(f: F) { var p: String? = null; p = f.get(1); println(p.length); p = f.same(null); println(p.length) }
fun java(i: I) { var p: String? = null; p = i.get(1); println(p.length); p = i.same(null); println(p.length) }
fun javaClass(e: E, b: Base) { var p: String? = null; p = e.get(1); println(p.length); p = b.get(1); println(p.length) }
fun main() {
    var p: String? = null
    p = D(None()).get(1)
    println(p.length)
}
// CASE: a nullable variable stays nullable after a useless elvis operator
// NAMES:
// FILE: Main.kt
fun other(d: D) { var p: String?; p = d.get(1) ?: null; println(p.length) }
fun main() {}
// CASE: what may be used without a check
// FILE: Main.kt
class Texts : I {
    override fun <T> get(i: Int): T = "abc" as T
    override fun <T> same(value: T): T = value
    override fun <T> list(i: Int): MutableList<T> = arrayListOf("abcd" as T)
    override fun s(): String = "abcde"
}
fun main() {
    val d = D(Texts())
    val i: I = Texts()
    var p: String? = null
    p = d.get<String>(1)
    println(p.length)
    p = d.same("ab")
    println(p.length)
    p = d.s()
    println(p.length)
    p = i.s()
    println(p.length)
    p = d.get(1) ?: ""
    println(p.length)
    p = d.get(1)!!
    println(p.length)
    p = d.first<String>()
    println(p.length)
    p = E().same("a")
    println(p.length)
    val q: String = d.get(1)
    println(q.length)
    println(d.list<String>(1)[0].length)
    val none = D(None())
    p = none.get(1)
    println(p?.length)
    p = none.same(null)
    println(p)
    val n: Int? = none.get(1)
    println(n)
}
