// A `var` that is declared with a smart cast value: the type of that cast has the read-only property that is meant, and that of a later cast hides its setter.
// CASE: a nullable type
// REJECT: unresolved reference: p
interface I
interface J
class M : I, J
val I.p: Int get() = 1
@set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("j") @set:JvmName("sj") var J.p: Int get() = 2; set(v) { println("J") }
@get:JvmName("any") @set:JvmName("sany") var Any.p: Int get() = 3; set(v) { println("any") }
fun f(a: Any?) {
    if (a is I?) {
        var t: Any? = a
        if (t is J) t.p = 1
    }
}
fun main() { f(M()) }
// CASE: a type parameter of two bounds
// REJECT: unresolved reference: p
interface I
interface K
interface J : K
class M : I, J
val <T> T.p: Int where T : K, T : I get() = 1
@set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("j") @set:JvmName("sj") var J.p: Int get() = 2; set(v) { println("J") }
@get:JvmName("any") @set:JvmName("sany") var Any.p: Int get() = 3; set(v) { println("any") }
fun f(a: Any) {
    if (a is I) {
        var t: Any = a
        if (t is J) t.p = 1
    }
}
fun main() { f(M()) }
// CASE: a receiver that may be null, in a class that hides the setter
// REJECT: val cannot be reassigned
interface I {
    @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int
    fun f(a: K) {
        if (a is I) {
            val t: Any? = a
            if (t is J?) run { with(t) { with("") { p = 2 } } }
        }
    }
}
interface J { val CharSequence.p: Int }
interface K : J
class M : I, K { override var String.p: Int get() = 1; set(v) { println("String $v") }
    override val CharSequence.p: Int get() = 2 }
fun main() { M().f(M()) }
