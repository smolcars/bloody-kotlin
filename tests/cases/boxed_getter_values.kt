// A property that Kotlin makes of a Java class's getter has the type of the
// Kotlin function that overrides it, an Int and not an Integer, also before the
// function is declared.
// FILE: lib/Adapter.java
public abstract class Adapter {
    public abstract int getItemCount();
    public abstract long getSize();
    public Integer getBoxed() { return 5; }
    public void setBoxed(Integer x) { }
}
// FILE: lib/lib.kt
open class P(val ids: List<String>) : Adapter() {
    fun valid(i: Int) = i in 0..<itemCount
    fun valid2(i: Int) = i in 0..itemCount
    fun valid3(i: Int) = i in 0 until itemCount
    fun valid4(i: Int) = i in itemCount downTo 1
    fun valid5(i: Long) = i in 0..<size
    fun valid6(i: Int) = i in 0..<boxed
    fun loop(): Int { var n = 0; for (i in 0..<itemCount) n += i; for (i in 0 until itemCount step 2) n += i; for (i in 0..boxed) n += i; return n }
    fun math() = itemCount + 1 to -itemCount
    fun cmp(i: Int) = itemCount > i && i < itemCount && itemCount == i + 1
    fun arr() = IntArray(itemCount) { itemCount }.sum()
    fun pass() = maxOf(itemCount, 2) + listOf(itemCount).size + ids[itemCount - 1].length
    fun str() = "$itemCount$size$boxed" + itemCount
    fun rep(): Int { var n = 0; repeat(itemCount) { n++ }; repeat(boxed) { n++ }; return n }
    fun when1() = when (itemCount) { in 0..<itemCount -> 1; itemCount -> 2; else -> 3 }
    fun local(): Int { val x = itemCount; var y = itemCount; y += itemCount; y++; return x + y }
    override fun getItemCount() = ids.size
    override fun getSize(): Long = ids.size.toLong()
}
class Q(ids: List<String>) : P(ids) {
    fun outer(i: Int) = object { fun f() = i in 0..<itemCount }.f()
    inner class R { fun g(i: Int) = i in 0..<itemCount && i in 0..<this@Q.itemCount }
    val l = { i: Int -> i in 0..<itemCount }
}
// FILE: Main.kt
fun main() {
    val p = P(listOf("a", "bb", "ccc"))
    println("${p.valid(2)} ${p.valid(3)} ${p.valid2(3)} ${p.valid3(3)} ${p.valid4(3)} ${p.valid5(2L)} ${p.valid6(5)}")
    println("${p.loop()} ${p.math()} ${p.cmp(2)} ${p.arr()} ${p.pass()} ${p.str()} ${p.rep()} ${p.when1()} ${p.local()}")
    val q = Q(listOf("a"))
    println("${q.outer(0)} ${q.R().g(1)} ${q.l(0)} ${2 in 0..<p.itemCount} ${p.itemCount in 1..<4}")
}
