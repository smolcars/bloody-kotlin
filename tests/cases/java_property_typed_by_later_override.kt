import l.*

// A Java property has the type of its Kotlin override, also one inferred later in the class.
class Ids : ArrayList<Int>()
class Ad(val ids: Ids) : Ada() {
    fun ok(p: Int) = p in 0..<itemCount
    fun ok2(p: Int) = p in 0 until itemCount
    fun ok3(p: Int) = p in 0..itemCount
    fun ok4(p: Int): Boolean { val c = itemCount; return p in 0..<c && p !in itemCount..9 }
    fun ok5(p: Long) = p in 0L..<long
    fun ok6(p: Int) = p in 0..<getItemCount()
    fun ok7(p: Int) = p in itemCount downTo 0
    fun loop(): Int { var s = 0; for (i in 0..<itemCount) s += i; for (i in itemCount downTo 1 step 2) s += i; for (i in 0 until itemCount step 2) s += i; return s }
    fun pick() = if (itemCount == 3) itemCount else 0
    override fun getItemCount() = ids.size
    override fun getLong() = 4L
}
fun out(a: Ada, p: Int) = listOf(p in 0..<a.itemCount, p in 0..a.itemCount, p in a.itemCount..9, p in 0..a.boxed, p in 0..<a.boxed, p.toLong() in 0L..<a.long, 'c' in 'a'..<a.ch, 1.5 in 0.0..<a.dbl, 1.5 in 0.0..a.dbl)
fun main() {
    val a = Ad(Ids().apply { add(1); add(2); add(3) })
    for (p in listOf(-1, 0, 2, 3, 4)) println(listOf(a.ok(p), a.ok2(p), a.ok3(p), a.ok4(p), a.ok5(p.toLong()), a.ok6(p), a.ok7(p), out(a, p)))
    println(a.loop()); println(a.pick())
}
// FILE: l/Ada.java
package l;
public abstract class Ada { public abstract int getItemCount(); public abstract long getLong(); public Integer getBoxed() { return 3; } public char getCh() { return 'd'; } public double getDbl() { return 1.5; } }
