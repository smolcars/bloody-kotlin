// Methods whose names have the characters that start and end a descriptor's parameters.
interface Op<T, R> { fun `go(I)`(t: T, l: Long): R; fun `x()`(t: T, i: Int = 7): Any? = "$t$i"; val `p()`: T; fun `d(x`(t: T): Any? = t; fun `f(VL`(t: T): R }
open class Plus(override val `p()`: String) : Op<String, String> {
    override fun `go(I)`(t: String, l: Long): String = t + l
    override fun `x()`(t: String, i: Int): String = "plus" + super.`x()`(t, i)
    override fun `d(x`(t: String): String = "$t!"
    override fun `f(VL`(t: String): String = "f$t"
}
@JvmInline value class Meters(val m: Long)
abstract class Middle<T> { open fun `m)V`(t: T): Any? = t; open fun `m(J)V`(m: Meters?): Any? = m }
class Last : Middle<Long>() {
    override fun `m)V`(t: Long): Long = t * 2
    override fun `m(J)V`(m: Meters?): Meters = m ?: Meters(1L)
}
interface Builder { fun `b()V`(): Any = "any"; val `v()`: Any get() = 1 }
interface TextBuilder : Builder { override fun `b()V`(): String = "text"; override val `v()`: String get() = "v" }
class Final : TextBuilder
class Delegating(b: Builder) : Builder by b
abstract class Names<T> : AbstractList<T>() { abstract fun `get(I)`(i: Int): T; override fun get(index: Int) = `get(I)`(index) }
class Texts : Names<String>() { override val size = 2; override fun `get(I)`(i: Int) = "t$i" }
class Private { private fun `f(I`(l: Long = 2L) = l; inner class In { fun u() = `f(I`() + `f(I`(3L) } }
fun shape(c: Class<*>) = c.declaredMethods.map { "${it.modifiers} $it" }.sorted().forEach(::println)

fun main() {
    val op: Op<String, String> = Plus("p")
    println(op.`go(I)`("a", 1L)); println(op.`x()`("b")); println(op.`p()`); println(op.`d(x`("c")); println(op.`f(VL`("d"))
    val m: Middle<Long> = Last()
    println(m.`m)V`(4L)); println(m.`m(J)V`(null))
    val b: Builder = Final()
    println(b.`b()V`()); println(b.`v()`); println(Delegating(b).`b()V`())
    println(Texts()); println(Private().In().u())
    for (c in listOf(Plus::class, Last::class, Final::class, Texts::class)) shape(c.java)
}
