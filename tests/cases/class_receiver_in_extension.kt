class Prop(val n: String)
class T(val tag: String) {
    fun Prop.block(b: T.() -> String): String = b() + n
    fun Prop.block2(b: context(T) () -> String): String = b() + n
    val f: T.(Int) -> String = { tag + it }
    fun Prop.call(): String = f(3)
    fun Prop.sum(): String { val g: Prop.() -> String = { n + tag }; return g() }
    fun go() = listOf(Prop("a").block { tag }, Prop("b").block2 { contextOf<T>().tag }, Prop("c").call(), Prop("d").sum())
}
fun main() { println(T("t:").go()) }
