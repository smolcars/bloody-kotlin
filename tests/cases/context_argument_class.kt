class Prop(val n: String)
class T(val tag: String) { fun Prop.plain(): String = build(n); fun go() = Prop("q").plain() }
context(t: T) fun build(x: String): String = t.tag + x
fun main() { println(T("t:").go()) }
