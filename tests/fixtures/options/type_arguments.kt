package p.q

annotation class Anno
enum class E { X }
typealias ET = E
typealias UnitT = Unit
object O
typealias OT<T> = O
typealias G<K> = Array<K>
class K<TP> {
    fun interface I {
        fun foo()
    }
}

@p<Int>.q.Anno
fun annotated() {}

inline fun <reified R> literals() = listOf(R<Any>::class, G<Int, Int>::class)

fun statics() = listOf(
    E<Int>.X,
    ET<Int>.entries,
    E<Int>.values(),
    K<Int>.I { },
)

fun objects() = listOf(
    Unit<Any>,
    UnitT<Any>,
    OT<Int>,
    O<Int>,
)
