// Null isn't a value of a reified T that is a primitive type, also where the inline function is in the same module.
inline fun <reified T> cast(value: Any?): Any? = value as T
inline fun <reified T : Any> bounded(value: Any?): T = value as T
inline fun <reified T : Int> number(value: Any?): Any? = value as T
inline fun <reified T> nullable(value: Any?): Any? = value as T?
inline fun <reified T> safe(value: Any?): Any? = value as? T
inline fun <reified S> forward(value: Any?): Any? = cast<S>(value)
inline fun <reified T> later(value: Any?): () -> Any? = { value as T }
inline fun <reified T> sum(values: List<Any?>): Any? { var last: T = values[0] as T; for (v in values) last = v as T; return last }
fun attempt(block: () -> Any?): String = try { "${block()}" } catch (e: RuntimeException) { "${e.javaClass.simpleName}: ${(e as? NullPointerException)?.message}" }

fun main() {
    for (v in listOf(null, 1, 'c', true, "s")) {
        println(attempt { cast<Int>(v) } + ", " + attempt { cast<Boolean>(v) } + ", " + attempt { cast<Char>(v) } + ", " + attempt { cast<Long>(v) })
        println(attempt { cast<Int?>(v) } + ", " + attempt { cast<UInt>(v) } + ", " + attempt { cast<String>(v) } + ", " + attempt { cast<IntArray>(v) })
        println(attempt { bounded<Int>(v) } + ", " + attempt { bounded<Int>(v) + 1 } + ", " + attempt { number<Int>(v) } + ", " + attempt { forward<Int>(v) })
        println(attempt { nullable<Int>(v) } + ", " + attempt { safe<Int>(v) } + ", " + attempt { later<Int>(v)() } + ", " + attempt { sum<Int>(listOf(1, v)) })
    }
}
