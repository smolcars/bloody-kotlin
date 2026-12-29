// REJECT: cannot infer type for type parameter 'T'. Specify it explicitly.
// REJECT: type mismatch: inferred type is Comparable<*> & Serializable but Int was expected
// REJECT: unresolved reference: size
// Nothing in these branches says what the `T` of the operator is, or its type isn't the one that is expected.
class Handle {
    operator fun <T> get(key: String): T? = null
    operator fun <T : Number> get(key: Int): T? = null
}
operator fun <T> String.unaryMinus(): T? = null
fun text() = "text"
fun <T> make(): T? = null

fun f(handle: Handle) {
    val a = handle["a"]
    val b = -"a"
    val c = handle["a"] ?: make()
    val d: Int = handle["a"] ?: text()
    val e = (handle["a"] ?: text()).size
    val g = if (handle["a"] == null) handle["a"] else make()
    val h: String = if (a == null) handle["a"] else text()
    val i = handle["a"] ?: missing()
    val j: Int = -"a" ?: text()
}
