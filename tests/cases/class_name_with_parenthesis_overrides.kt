// Overrides, bridges and collections whose types have a class with a `)` in its name.
class `A)J`(val v: Int) : Comparable<`A)J`> {
    override fun compareTo(other: `A)J`): Int = v.compareTo(other.v)
    override fun equals(other: Any?) = other is `A)J` && other.v == v
    override fun hashCode() = v
    override fun toString() = "A$v"
}
@JvmInline value class Meters(val m: Long)

interface Op<T, R> { fun apply(t: T, l: Long): R; fun twice(t: T, i: Int = 7): Any? = "$t$i"; var last: T }
open class Plus(override var last: `A)J`) : Op<`A)J`, `A)J`> {
    override fun apply(t: `A)J`, l: Long): `A)J` = `A)J`(t.v + l.toInt()).also { last = t }
    override fun twice(t: `A)J`, i: Int): String = "plus" + super.twice(t, i)
}
abstract class Middle<T> { open fun make(t: T): Any? = t; abstract fun long(t: T): Long; open fun meters(t: T, m: Meters?): Meters? = m }
class Last : Middle<`A)J`>() {
    override fun make(t: `A)J`): `A)J` = `A)J`(t.v * 2)
    override fun long(t: `A)J`): Long = t.v.toLong()
    override fun meters(t: `A)J`, m: Meters?): Meters = m ?: Meters(t.v.toLong())
}
interface Builder { fun build(a: `A)J`): Any = "any" + a.v; fun count(a: `A)J`): Number? = a.v }
interface TextBuilder : Builder { override fun build(a: `A)J`): String = "text" + a.v; override fun count(a: `A)J`): Long = 1L }
class Final : TextBuilder
class Delegating(b: Builder) : Builder by b

class Items(val under: MutableList<`A)J`>) : AbstractMutableList<`A)J`>() {
    override val size get() = under.size
    override fun get(index: Int) = under[index]
    override fun add(index: Int, element: `A)J`) = under.add(index, element)
    override fun removeAt(index: Int) = under.removeAt(index)
    override fun set(index: Int, element: `A)J`) = under.set(index, element)
}
class Only(val a: `A)J`) : Collection<`A)J`> {
    override val size = 1
    override fun isEmpty() = false
    override fun contains(element: `A)J`) = element == a
    override fun containsAll(elements: Collection<`A)J`>) = elements.all { it == a }
    override fun iterator() = listOf(a).iterator()
}
class Rows(val under: HashMap<`A)J`, `A)J`>) : MutableMap<`A)J`, `A)J`> by under {
    override fun get(key: `A)J`): `A)J`? = under[key]
    override fun remove(key: `A)J`): `A)J`? = under.remove(key)
    override fun containsKey(key: `A)J`) = under.containsKey(key)
    override fun containsValue(value: `A)J`) = under.containsValue(value)
}
class Names : AbstractMap<`A)J`, Long>() { override val entries = setOf(java.util.AbstractMap.SimpleEntry(`A)J`(1), 5L)) }
fun shape(c: Class<*>) = c.declaredMethods.map { "${it.modifiers} $it" }.sorted().forEach(::println)

fun main() {
    val a = `A)J`(3)
    val op: Op<`A)J`, `A)J`> = Plus(a)
    println(op.apply(a, 4L)); println(op.twice(a)); println(op.last); op.last = `A)J`(8); println(op.last)
    val m: Middle<`A)J`> = Last()
    println(m.make(a)); println(m.long(a)); println(m.meters(a, null))
    val b: Builder = Final()
    println(b.build(a)); println(b.count(a)); println(Delegating(b).build(a)); println((b as TextBuilder).count(a))
    val items = Items(mutableListOf(a))
    items.add(`A)J`(1)); items.sort(); println(items); println(items.remove(a)); println(items.contains(a)); println(items.indexOf(`A)J`(1)))
    val any: java.util.Collection<Any?> = Only(a) as java.util.Collection<Any?>
    println(any.contains(a)); println(any.contains("a")); println(Only(a).toTypedArray().size)
    val rows = Rows(hashMapOf(a to `A)J`(4)))
    println(rows[a]); println(rows.containsValue(a)); println(rows.remove(a)); println(rows.size); println(rows.getOrDefault(a, a))
    println(Names()[`A)J`(1)]); println(listOf(a, `A)J`(2)).max())
    for (c in listOf(Plus::class, Last::class, Final::class, Items::class, Only::class, Rows::class, Names::class, `A)J`::class)) shape(c.java)
}
