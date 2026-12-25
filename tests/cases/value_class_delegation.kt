// FILE: lib/Lib.kt
package lib
interface Named { val name: String; var count: Int; fun hi(a: Int = 1) = "hi$a $name"; fun plain(x: String): String; fun two(a: Int = 1, vararg b: Int) = "$a${b.size}$name"; fun <T> gen(t: T, s: String = "d"): T = t; suspend fun wait(a: Int = 3) = a }
class Plain(override val name: String) : Named { override var count = 0; override fun plain(x: String) = x + name }
interface Cell<T> { var item: T; val shown: T; fun put(t: T): T; suspend fun later(t: T): T }
class IntCell(override var item: Int) : Cell<Int> { override val shown get() = item; override fun put(t: Int) = item.also { item = t }; override suspend fun later(t: Int) = t + item }
@JvmInline value class LibInt(val value: Int) : Comparable<Int> by value
@JvmInline value class LibLong(val value: Long) : Comparable<Long> by value
@JvmInline value class LibNested(val value: LibInt) : Comparable<Int> by value
@JvmInline value class LibNamed(val named: Named) : Named by named
@JvmInline value class LibCell(val cell: Cell<Int>) : Cell<Int> by cell
@JvmInline value class LibOwn(val cell: Cell<Int>) : Cell<Int> by cell { override var item: Int get() = 40; set(v) { cell.item = v }; override fun put(t: Int) = -t }
@JvmInline value class LibOver(val value: Long) : Cell<Long> {
  override var item: Long get() = value; set(v) { println("set $v") }
  override val shown: Long get() = value + 1
  override fun put(t: Long) = t
  override suspend fun later(t: Long) = t
  fun inside(): Long { item = 1; item += 2; this.item++; return item }
}
// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
@JvmInline value class Id(val value: Int) : Comparable<Int> by value
@JvmInline value class Letter(val value: Char) : Comparable<Char> by value
@JvmInline value class Size(val value: UInt) : Comparable<UInt> by value
@JvmInline value class Nested(val value: Id) : Comparable<Int> by value
@JvmInline value class Words(val value: List<String>) : List<String> by value
@JvmInline value class NamedV(val named: Named) : Named by named
@JvmInline value class CellV(val cell: Cell<Int>) : Cell<Int> by cell
class Ref(value: Int) : Comparable<Int> by value
fun <T> cmp(c: Comparable<T>, t: T) = c.compareTo(t)
fun named(n: Named) { n.count = 3; n.count += 2; n.count++; println("${n.name} ${n.count} ${n.hi()} ${n.hi(2)} ${n.plain("x")}") }
fun cell(c: Cell<Int>) { c.item = 5; c.item += 2; c.item++; println("${c.item} ${c.shown} ${c.put(6)} ${c.shown}"); start { c.later(1) } }
fun start(f: suspend () -> Any?) = f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it) })
fun main() { println(Id(3)); println(Id(3).compareTo(4)); val c: Comparable<Int> = Id(5); println(c.compareTo(1))
  println("${Id(3) < 4} ${Letter('b') > 'a'} ${cmp(Letter('a'), 'b')} ${Size(3u) > 2u} ${cmp(Size(3u), 4u)} ${Nested(Id(1)) < 1} ${cmp(Nested(Id(1)), 0)} ${Ref(3) < 4} ${cmp(Ref(3), 3)}")
  println("${LibInt(3) < 4} ${cmp(LibInt(3), 4)} ${LibLong(3) > 2L} ${cmp(LibLong(3), 4L)} ${LibNested(LibInt(1)) < 2} ${cmp(LibNested(LibInt(1)), 0)}")
  val n = NamedV(Plain("n")); n.count = 3; n.count += 2; n.count++; println("${n.name} ${n.count} ${n.hi()} ${n.hi(2)} ${n.plain("x")}"); named(n)
  val l = LibNamed(Plain("l")); l.count = 3; l.count += 2; l.count++; println("${l.name} ${l.count} ${l.hi()} ${l.hi(2)} ${l.plain("x")}"); named(l)
  println("${n.two()} ${n.two(2)} ${n.two(3, 4, 5)} ${n.two(b = intArrayOf(1))} ${n.gen(4)} ${n.gen(4, "e")}"); start { n.wait() + n.wait(4) }
  println("${l.two()} ${l.two(2)} ${l.two(3, 4, 5)} ${l.two(b = intArrayOf(1))} ${l.gen(4)} ${l.gen(4, "e")}"); start { l.wait() + l.wait(4) }
  val v = CellV(IntCell(1)); v.item = 5; v.item++; println("${v.item} ${v.shown} ${v.put(6)}"); start { v.later(2) }; cell(v)
  val w = LibCell(IntCell(1)); w.item = 5; w.item++; println("${w.item} ${w.shown} ${w.put(6)}"); start { w.later(2) }; cell(w)
  val o = LibOwn(IntCell(1)); o.item = 5; o.item++; println("${o.item} ${o.shown} ${o.put(6)}"); cell(o)
  val p = LibOver(9); p.item = 5; p.item += 2; println("${p.item} ${p.shown} ${p.put(6)} ${p.inside()}"); val q: Cell<Long> = p; q.item = 6; q.item++; println("${q.item} ${q.shown} ${q.put(7)}")
  val s = Words(listOf("a", "b")); val i: List<String> = s; println("${s.size} ${s[1]} ${"a" in s} $s ${i.size} ${i[0]} ${i.indexOf("b")} ${i.map { it + 1 }}")
  var m: LibCell? = null; m?.item = 4; m = w; m?.item = 4; m?.item += 2; println(m?.item)
}
