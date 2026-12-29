// CASE: of a library
fun run(items: List<Any>, s: Session) {
    val first = items.filterIsInstance<Item>().firstOrNull { it.key == "b" }
    first?.let { with(it) { s.onClick() } }
    for (i in items) when (i) { is Item -> { listOf(1).forEach { with(i) { s.onClick() } } }; is Base -> { with(i) { s.onClick(); println(s.twice(4)) } } }
    first?.apply { s.onClick() }
    first?.run { s.onClick() }
}
fun main() { run(listOf(Item("a", { println("a $name") }), "x", Item("b", { println("b $name"); close() }), Sub { println("sub $name") }), Session("s")) }
// FILE: lib/Lib.kt
class Session(val name: String) { fun close() = println("close $name") }
class Item(val key: String, val onClick: Session.() -> Unit)
abstract class Base { abstract val onClick: Session.() -> Unit; val twice: Session.(Int) -> Int = { it * 2 + name.length } }
class Sub(override val onClick: Session.() -> Unit) : Base()
// CASE: beside extensions, in a subclass and of a value that may be null
import lib.*
class Sub : Base() { fun f(s: Session) = s.twice(5); val g = { s: Session -> s.twice(1) } }
class Holder(val onClick: Session.() -> Unit) { fun f(s: Session, i: Item) { with(i) { s.onClick() }; s.onClick() } }
fun main() {
    val s = Session("s"); val i = Item({ println("item $name") }, { "plain" })
    println(Sub().f(s)); println(Sub().g(s))
    with(i) { s.onClick(); println(s.plain()) }
    val n: Item? = i
    with(n) { s.onClick(); if (this != null) s.onClick() }
    val a: Any = i
    with(a) { s.onClick(); if (this is Item) s.onClick() }
    s.onClick()
    Holder { println("holder $name") }.f(s, i)
    n.apply { s?.onClick() }
}
// FILE: lib/Lib.kt
package lib
class Session(val name: String)
class Item(val onClick: Session.() -> Unit, val plain: () -> String)
abstract class Base { val twice: Session.(Int) -> Int = { it * 2 + name.length } }
fun Session.plain() = "extension plain $name"
fun Session.onClick() { println("extension onClick $name") }
// CASE: of a smart cast
class Session(val name: String) { fun close() = println("close $name") }
class Item(val key: String, val onClick: Session.() -> Unit, val label: (Int) -> String = { "l$it" })
fun run(items: List<Any>, s: Session) {
    val first = items.filterIsInstance<Item>().firstOrNull { it.key == "b" }
    first?.let { with(it) { s.onClick() } }
    for (i in items) if (i is Item) { with(i) { s.onClick(); println(label(2)) }; i.run { s.onClick() } }
    first?.apply { s.onClick() }
}
fun main() { run(listOf(Item("a", { println("a $name") }), "x", Item("b", { println("b $name"); close() })), Session("s")) }
