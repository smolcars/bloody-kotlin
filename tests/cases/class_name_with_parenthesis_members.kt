// Members whose types have a class with a `)` in its name: a value class's, extensions, and those of
// functional interfaces and of Java's generic types.
import j.*
import l.*

@JvmInline value class Tag(val s: String) : Named<`A)J`>, Marked {
    override fun name(t: `A)J`, l: Long): String = "$s${t.v}$l"
    override fun name(t: `B)J`, l: Long): String = "$s${t.s}$l"
    override fun mark(a: `A)J`): Any = "$s mark"
    override fun with(l: Long): `A)J` = `A)J`(l.toInt())
}
interface Marked { fun mark(a: `A)J`): Any; fun with(l: Long): Any }
open class Shapes : Exts<Int>() {
    override fun `A)J`.area(t: Int, l: Long): String = "int " + v
    override fun `B)J`.area(t: Int, l: Long): String = "b " + s
    open fun `A)J`.own(l: Long): Any = l
    open fun `B)J`.own(l: Long): Any = s
    fun all(a: `A)J`, b: `B)J`) = a.area(1, 2L) + b.area(1, 2L) + a.own(3L) + b.own(3L) + Tag("m").area(1, 4L)
}
class Special : Shapes() { override fun `A)J`.own(l: Long): String = "special$l" }
class Store : Sink<`A)J`>, Base<`A)J`>() {
    override fun put(t: `A)J`, l: Long): `A)J` = `A)J`(t.v + l.toInt())
    override fun first(t: `A)J`?): Boolean = t != null
    override fun getItem(): `A)J` = `A)J`(8)
}
fun run(s: Step<Long>, a: `A)J`) = s.go(a, 2L)
fun again(s: Sub, a: `A)J`) = s.go(a, 3L)
fun shape(c: Class<*>) = c.declaredMethods.map { "${it.modifiers} ${it.toGenericString()}" }.sorted().forEach(::println)

fun main() {
    val a = `A)J`(3); val b = `B)J`("b")
    val n: Named<`A)J`> = Tag("t"); val m: Marked = Tag("u")
    println(n.name(a, 1L)); println(n.name(b, 1L)); println(m.mark(a)); println((m.with(6L) as `A)J`).v); println(Tag("v").with(7L).v)
    println(Shapes().all(a, b)); println(Special().all(a, b))
    println(run({ x, l -> x.v + l }, a)); println(again({ x, l -> x.v * l }, a)); println(again(Sub { x, _ -> x.v.toLong() }, a))
    val s: Sink<`A)J`> = Store()
    println(s.put(a, 4L).v); println(s.both(a, 1L).v); println(Store().first(null)); println(Store().item.v); println(Base.pick(a, 1L).v)
    println(Sink<`A)J`> { x, l -> `A)J`(x.v - l.toInt()) }.put(a, 1L).v)
    for (c in listOf(Tag::class, Shapes::class, Special::class, Store::class)) shape(c.java)
}
// FILE: lib/l.kt
package l

class `A)J`(val v: Int)
class `B)J`(val s: String)
interface Named<T> { fun name(t: T, l: Long): String; fun name(t: `B)J`, l: Long): String = "B" }
abstract class Exts<T> {
    abstract fun `A)J`.area(t: T, l: Long): Any?
    abstract fun `B)J`.area(t: T, l: Long): Any?
    fun Any.area(t: T, l: Long): String = "any$t$l"
}
fun interface Step<R> { fun go(a: `A)J`, l: Long): R }
fun interface Sub : Step<Long> { override fun go(a: `A)J`, l: Long): Long }
// FILE: lib/j/Sink.java
package j;
public interface Sink<T> { T put(T t, long l); default T both(T t, long l) { return put(put(t, l), l); } }
// FILE: lib/j/Base.java
package j;
public abstract class Base<T> {
    public boolean first(T t) { return true; }
    public T getItem() { return null; }
    public static <T> T pick(T t, long l) { return t; }
}
