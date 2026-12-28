// Null of a nullable value class passes a cast to what the class is already, and no other. In a copy, S & Any counts as S.
import kotlin.reflect.typeOf

interface Shown
@JvmInline value class Id(val n: Int) : Shown
@JvmInline value class Name(val s: String)

inline fun <reified T> ofName(value: Name?): Any? = value as T
inline fun <reified T : Int> ofBounded(value: T): Any? = value as T
fun <T : UInt> ofBounded(value: T): Any? = value as T
inline fun <reified T> type(sample: T): String = "${T::class.simpleName} ${typeOf<T>()} ${(null as Any?) is T}"
inline fun <reified S> notNullType(sample: S): String = type(sample!!)
inline fun <reified T> like(value: Any?, sample: T): Any? = value as T
inline fun <reified S> notNullLike(value: Any?, sample: S): Any? = like(value, sample!!)
fun plain(value: UInt?): Any = value as Any
fun plain(value: Id?): Shown = value as Shown
fun plain(value: Name?): Any = value as Any
@Suppress("CAST_NEVER_SUCCEEDS") fun other(value: Name?): Comparable<*> = value as Comparable<*>

// To a type parameter that isn't reified, null passes, too.
fun <T : Any> toAny(value: UInt?): T = value as T
fun <T : Shown> toShown(value: Id?): T = value as T
fun <T> toNotNull(value: UInt?): T & Any = value as (T & Any)
fun <T : Any> ofText(value: String?): T = value as T

fun attempt(block: () -> Any?): String = try { "${block()}" } catch (e: RuntimeException) { "${e.javaClass.simpleName.take(5)} ${(e as? NullPointerException)?.message?.drop(38)}" }

fun main() {
    for (v in listOf(null, Name("n"))) {
        println(attempt { ofName<Int>(v) } + ", " + attempt { ofName<Int?>(v) } + ", " + attempt { ofName<Name>(v) } + ", " + attempt { ofName<Any>(v) })
        println(attempt { plain(v) } + ", " + attempt { other(v) })
    }
    println(attempt { plain(null as UInt?) } + ", " + attempt { plain(1u) } + ", " + attempt { plain(null as Id?) } + ", " + attempt { plain(Id(4)) })
    for (v in listOf(null, 1)) {
        println(attempt { notNullLike<Int?>(v, 1) } + ", " + attempt { notNullLike<Int>(v, 1) } + ", " + attempt { notNullLike<String?>(v, "s") } + ", " + attempt { notNullLike<String>(v, "s") })
    }
    println(attempt { ofBounded(3) } + ", " + attempt { ofBounded(4u) })
    println(notNullType<Int?>(1) + ", " + notNullType<Int>(1) + ", " + notNullType<String?>("s") + ", " + notNullType<String>("s"))
    println(listOf(attempt { toAny<String>(null) }, attempt { toShown<Shown>(null) }, attempt { toNotNull<String?>(null) }, attempt { ofText<Any>(null) }, attempt { toShown<Shown>(Id(5)) }))
    val nothing: Any? = null
    println(listOf(attempt { nothing as Number }, attempt { nothing as CharSequence }, attempt { nothing as Throwable }, attempt { nothing as Enum<*> }, attempt { nothing as Annotation }, attempt { nothing as Cloneable }))
    class Local
    println(attempt { (null as Any?) as Local })
}
