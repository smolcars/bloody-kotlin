import l.*

// Which classes get a constructor without parameters, and what others may call.
data class A(val x: List<Int> = emptyList(), val y: String = "y")
class Out {
    private data class P(val x: List<Int> = emptyList(), val y: String = "y")
    protected class Q(val x: Int = 1)
    internal class R(val x: Int = 1)
    inner class I(val x: Int = 1)
    private class U(val x: UInt = 1u)
    private class V private constructor(val x: Int = 1)
    private class W internal constructor(val x: Int = 1)
    private class X(val x: Int = 1, val y: Int)
    private class Y(val x: Int = 1) { constructor() : this(5) }
    private abstract class Z(val x: Int = 1)
    private enum class E(val x: Int = 1) { A, B() }
    private annotation class N(val x: Int = 1)
    class G { private class H(val x: Int = 1) }
    companion object { private class C(val x: Int = 1) }
}
private class Top(val x: Int = 1, val s: String = "s")
private open class TopO @JvmOverloads constructor(val x: Int = 1, val s: String = "s")
fun main() {
    class Loc(val x: Int = 1)
    fun show(c: Class<*>) { println(c.name + " " + c.declaredConstructors.map { java.lang.reflect.Modifier.toString(it.modifiers) + it.isSynthetic + it.parameterTypes.map { p -> p.simpleName } }.sorted()) }
    show(A::class.java); show(Top::class.java); show(TopO::class.java); show(Loc::class.java)
    fun all(c: Class<*>) { for (d in c.declaredClasses.sortedBy { it.name }) { show(d); all(d) } }
    all(Out::class.java)
    show(Class.forName("l.LibP"))
}
// FILE: lib/L.kt
package l
private class LibP(val x: Int = 1)
