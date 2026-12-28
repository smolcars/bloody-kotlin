interface Getter<T> { fun get(): T }
inline fun <T> wrap(crossinline get: () -> T) = object : Getter<T> {
    override fun get(): T = get()
}
class Box(val x: String) {
    val value = wrap { x }
}
val top = wrap { "top" }
fun main() {
    val b = Box("nested")
    check(b.value.get() == "nested")
    check(top.get() == "top")
    for (v in listOf(b.value, top)) {
        check(!v.javaClass.name.contains('<'))
        check(!v.javaClass.name.contains('>'))
    }
}
