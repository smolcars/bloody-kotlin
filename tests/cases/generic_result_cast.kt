fun interface M<T> { fun map(s: String): T }
class D
fun <T> arg(a: Any?): T = a as T
fun main() { val raw: Any = M<Any> { it }; val m = arg<M<D?>>(raw); println(listOf(m.map("x")).size) }
