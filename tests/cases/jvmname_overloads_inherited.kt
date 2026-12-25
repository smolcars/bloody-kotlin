open class B<T> {
    fun f(a: T, b: List<String>) = "strings"
    @JvmName("ints") fun f(a: T, b: List<Int>) = "ints"
    fun h(vararg events: String) = "vararg" + events.size
    @JvmName("array") fun h(events: Array<String>) = "array" + events.size
}
open class I<T> : B<T>()
class M : I<String>() {
    fun t() = f("", listOf(1)) + f("", listOf("")) + h("a") + super.h("a") + h(arrayOf("a", "b"))
}
fun main() {
    val m = M()
    println(m.f("", listOf(1)) + m.f("", listOf("")))
    println(m.h("a") + m.h("a", "b") + m.h(arrayOf("a")) + m.h(*arrayOf("a")))
    println(with(m) { h("a") } + m.t())
}
