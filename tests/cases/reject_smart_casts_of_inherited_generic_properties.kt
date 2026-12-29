
// CASE: null is known, or nothing is
// REJECT: type mismatch: inferred type is
open class P<X>(val v: X)
class Q<T>(x: T) : P<T>(x) {
    fun a(): T & Any { if (v == null) return v; throw Error() }
    fun b(): T & Any { return v }
    fun c(): Any { if (v == null) print(1); return v }
}
class R(x: Any?) : P<Any?>(x) { fun b(): String { if (v is String || v is Int) return v; return "" } }
fun main() {}
// CASE: the same property of two receivers
// REJECT: only safe (?.) or non-null asserted (!!.) calls
open class P<X>(val v: X)
class R(x: String?) : P<String?>(x) {
    fun a(): Int { if (v == null) print(1); return v.length }
    fun b(): Int { if (v != null) print(1); return v.length }
    inner class In : P<String?>(null) {
        fun a(): Int { if (this@R.v != null) return v.length; return 0 }
        fun b(): Int { if (v != null) return this@R.v.length; return 0 }
    }
    fun c(o: P<String?>): Int = with(o) { if (this@R.v != null) v.length else 0 }
}
class S(x: Any?) : P<Any?>(x) { fun a(): Int { if (v is String?) return v.length; return 0 } }
fun main() {}
