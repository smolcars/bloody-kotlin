// Null isn't a value of a reified T that is a primitive type, also where the inline function is in the same module.
inline fun <reified T> cast(value: Any?): Any? = value as T
inline fun <reified T : Any> bounded(value: Any?): T = value as T
inline fun <reified T : Int> number(value: Any?): Any? = value as T
inline fun <reified T> nullable(value: Any?): Any? = value as T?
inline fun <reified T> safe(value: Any?): Any? = value as? T
inline fun <reified S> forward(value: Any?): Any? = cast<S>(value)
inline fun <reified T> later(value: Any?): () -> Any? = { value as T }
inline fun <reified T> sum(values: List<Any?>): Any? { var last: T = values[0] as T; for (v in values) last = v as T; return last }
inline fun <reified T> notNull(value: Any?): Any? = value as (T & Any)
inline fun <reified T> ofUInt(value: UInt?): Any? = value as T
inline fun <reified T> ofId(value: Id?): Any? = value as T
class Outer { class Nested }
@JvmInline value class Id(val n: Int)
fun attempt(block: () -> Any?): String = try { "${block()}" } catch (e: RuntimeException) { "${e.javaClass.simpleName}: ${(e as? NullPointerException)?.message}" }

fun main() {
    for (v in listOf(null, 1, 'c', true, "s")) {
        println(attempt { cast<Int>(v) } + ", " + attempt { cast<Boolean>(v) } + ", " + attempt { cast<Char>(v) } + ", " + attempt { cast<Long>(v) })
        println(attempt { cast<Int?>(v) } + ", " + attempt { cast<UInt>(v) } + ", " + attempt { cast<String>(v) } + ", " + attempt { cast<IntArray>(v) })
        println(attempt { bounded<Int>(v) } + ", " + attempt { bounded<Int>(v) + 1 } + ", " + attempt { number<Int>(v) } + ", " + attempt { forward<Int>(v) })
        println(attempt { nullable<Int>(v) } + ", " + attempt { safe<Int>(v) } + ", " + attempt { later<Int>(v)() } + ", " + attempt { sum<Int>(listOf(1, v)) })
        println(attempt { notNull<Int?>(v) } + ", " + attempt { notNull<Int>(v) } + ", " + attempt { notNull<String?>(v) } + ", " + attempt { notNull<UInt?>(v) })
    }
    for (v in listOf(null, 1u)) {
        println(attempt { ofUInt<Int>(v) } + ", " + attempt { ofUInt<UInt>(v) } + ", " + attempt { ofUInt<UInt?>(v) } + ", " + attempt { ofUInt<Any>(v) })
    }
    for (v in listOf(null, Id(3))) {
        println(attempt { ofId<Int>(v) } + ", " + attempt { ofId<Id>(v) } + ", " + attempt { ofId<String>(v) } + ", " + attempt { (v as Any?) as Id } + ", " + attempt { v?.n as Any })
    }
    println(attempt { (null as Any?) as Outer } + ", " + attempt { (null as Any?) as Outer.Nested } + ", " + attempt { (null as Any?) as Map<String, Outer> })
}
