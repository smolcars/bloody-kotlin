// CASE: var and delegate
// NAMES:
fun g(): Boolean = false
fun f() {
    var _ = g()
    val _ by lazy { 10 }
    val _: Int
}
// CASE: error suppression and versions named by constants
// NAMES:
const val DIAG = "INVISIBLE_REFERENCE"
const val VERSION = "99.9"
@Suppress(DIAG)
fun bar() {}
@SinceKotlin(VERSION)
fun since() {}
// CASE: override by inline
// NAMES:
interface I {
    fun foo()
    fun bar(): Int
}
class C : I {
    override inline fun foo() {}
    @Suppress("OVERRIDE_BY_INLINE")
    override inline fun bar() = 1
}
open class O : I {
    final override inline fun foo() {}
    override fun bar() = 2
    private inline fun p() {}
}
// CASE: deprecated local delegate operators
// NAMES:
import kotlin.reflect.KProperty
class S
@Deprecated("get") operator fun S.getValue(t: Any?, p: KProperty<*>) = 1
@Deprecated("set") operator fun S.setValue(t: Any?, p: KProperty<*>, v: Int) {}
fun f(s: S) {
    val a by s
    var b by s
    b = a
}
