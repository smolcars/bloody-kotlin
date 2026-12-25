class Prop(val n: String)
abstract class Tr { abstract val tag: String }
context(t: Tr) fun build(x: String?, block: StringBuilder.() -> Unit = {}): String = t.tag + x + StringBuilder().apply(block)
class T(override val tag: String) : Tr() {
    fun Prop.plain(): String = requireNotNull(n.let { g -> val c = build(x = g); if (c.length > 100) build(null) { append(c) } else c })
    fun run() = listOf(Prop("a"), Prop("b")).map { it.plain() }
}
fun main() { println(T("t:").run()) }
