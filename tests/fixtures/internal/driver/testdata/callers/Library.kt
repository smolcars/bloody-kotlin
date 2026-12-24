package library

class Text(val value: String)
open class Parent { fun label(id: Int): String = id.toString() }
fun label(text: Text, vararg args: Any) = text.value
fun Icon(text: Text, name: String?) = text.value + name
fun interface Wrap { fun render(body: () -> Unit) }
fun Wrap(outer: Wrap, body: () -> Unit) { outer.render(body) }
