import l.*
import java.io.IOException as X

// What Java may have to catch: every method that a declaration with @Throws becomes declares it.
class C @Throws(X::class) constructor(@get:Throws(X::class) val ctorProp: Int = 1) {
    @get:Throws(X::class) val a get() = 1
    val b: Int @Throws(X::class) get() = 1
    @get:Throws(X::class) @set:Throws(X::class) var c = 1
    var d: Int get() = 1; @Throws(X::class) set(v) {}
    @Throws(X::class) constructor(s: String) : this(1)
    @Throws(X::class) @JvmOverloads fun ov(x: Int = 1, y: Int = 2) {}
    @get:Throws(X::class) val lz by lazy { 1 }
    companion object { @JvmStatic @Throws(X::class) fun st() {}; @get:JvmStatic @get:Throws(X::class) val sp get() = 1; @Throws(X::class) internal fun intr() {} }
    @Throws(X::class) private fun priv(x: Int = 3) {}
    fun callPriv() { val r = Runnable { priv() }; r.run() }
    @Throws(X::class) fun <T> gen(t: T): T = t
    @get:Throws(X::class) val Int.ext get() = 1
}
interface I { @get:Throws(X::class) val a: Int; @Throws(X::class) fun f(x: Int = 1): Int = 1; @get:Throws(X::class) val b: Int get() = 1; @set:Throws(X::class) var c: Int }
class J1 : I { override val a = 1; override var c = 1 }
class J2(i: I) : I by i
class J3(k: K) : K by k
class J4 : K { override val ka = 1 }
@JvmInline value class V(@get:Throws(X::class) val i: Int) : I { override val a: Int @Throws(X::class) get() = 1; @set:Throws(X::class) override var c: Int get() = 1; set(v) {}; @get:Throws(X::class) val own: Int get() = 1 }
@JvmInline value class W(val i: K) : K by i
@get:Throws(X::class) val top get() = 1
@Throws(X::class) fun topF(x: Int = 1) {}
@Throws(X::class) suspend fun sus() {}
@Throws(X::class, IllegalStateException::class) fun two() {}
@Throws fun none() {}
enum class E { A { override fun f() {} }; @Throws(X::class) open fun f() {} }
open class G<T> { @Throws(X::class) open fun g(t: T) {}; open val p: Any @Throws(X::class) get() = 1 }
class H : G<String>() { override fun g(t: String) {}; override val p: String @Throws(IllegalStateException::class) get() = "" }
sealed class S @Throws(X::class) constructor(val a: Int = 1) { @Throws(X::class) constructor(s: String, t: Int = 2) : this(1) }
class P @Throws(X::class) private constructor(val a: Int) { companion object { fun mk() = P(1) }; class N { fun f() = P(2) } }
class O @Throws(X::class) @JvmOverloads constructor(val a: Int = 1, val b: Int = 2)
class O2 { @Throws(X::class) @JvmOverloads constructor(a: Int = 1, b: String = "") }
class Prot { @Throws(X::class) protected fun p() {}; @Throws(X::class) private fun q() {}; inner class I { fun f() { q() } }; @get:Throws(X::class) private val w get() = 1; @get:Throws(X::class) @set:Throws(X::class) private var ww = 1; fun g() = Runnable { ww = w }; @Throws(X::class) @Synchronized fun sy() {}; @Throws(X::class) internal inline fun inl(f: () -> Unit) { f() }; @get:Throws(X::class) internal val iv get() = 1; @get:Throws(X::class) @get:JvmName("nm") val nn get() = 1 }
object Ob { @JvmStatic @Throws(X::class) fun s() {}; @get:Throws(X::class) @JvmStatic val v = 1; @get:Throws(X::class) @set:Throws(X::class) @JvmStatic var vv = 1 }
interface Cm { companion object { @JvmStatic @Throws(X::class) fun s() {}; @JvmStatic @get:Throws(X::class) val v get() = 1 } }
class Cc { companion object { @JvmStatic @get:Throws(X::class) var v = 1; @JvmStatic @get:Throws(X::class) var w: Int get() = 1; @Throws(X::class) set(v) {}; @JvmStatic @JvmOverloads @Throws(X::class) fun o(a: Int = 1) {} } }
abstract class Ab { @Throws(X::class) abstract fun a(); @get:Throws(X::class) abstract val b: Int; @get:Throws(X::class) protected abstract var c: Int; @Throws(X::class) external fun e(); @Throws(X::class) open suspend fun su() {} }
@get:Throws(X::class) lateinit var li: String
@get:Throws(X::class) @set:Throws(X::class) var String.ex: Int get() = 1; set(v) {}
@Throws(X::class) context(a: Int) fun cx() {}
class St(val a: @JvmSuppressWildcards List<Int>) { @Throws(X::class, IllegalStateException::class) constructor() : this(emptyList()); @Throws(exceptionClasses = [X::class, Error::class]) fun na() {}; @Throws(kotlin.io.AccessDeniedException::class) fun al() {}; @Throws(CancellationException::class) fun nested() {}; class CancellationException : Exception() }
class Al { @kotlin.Throws(X::class) fun g() {}; @kotlin.jvm.Throws(X::class) fun h() {} }
data class Dt @Throws(X::class) constructor(val a: Int = 1)
enum class En @Throws(X::class) constructor(val a: Int = 1) { A }
class Kv @Throws(X::class) constructor(val v: V, val b: Int = 1)
class Kp @Throws(X::class) private constructor(val v: V) { companion object { fun mk() = Kp(V(1)) } }
class Ge : l.Ge<String>
class Cp(@get:Throws(X::class) override val p: String) : l.Gp<Any>
fun main() {
    for (n in listOf("C", "C\$Companion", "I", "J1", "J2", "J3", "J4", "V", "W", "E", "G", "H", "I\$DefaultImpls", "l.K", "l.LKt", "S", "P", "O", "O2", "Prot", "Ob", "Cm", "Cm\$Companion", "Cc", "Cc\$Companion", "Ab", "St", "Al", "Dt", "En", "Kv", "Kp", "Ge", "Cp", "MainKt")) {
        val c = Class.forName(n)
        println(n)
        for (m in (c.declaredMethods.toList<java.lang.reflect.Executable>() + c.declaredConstructors).filter { !it.isSynthetic || n in listOf("Kv", "Kp", "Ge", "Cp") }.sortedBy { it.toString() }) if (m.exceptionTypes.size > 0) println("  $m")
    }
}
// FILE: lib/L.kt
package l
import java.io.IOException as X
interface K { @get:Throws(X::class) val ka: Int; @Throws(X::class) fun kf(x: Int = 1): Int = 1; @get:Throws(X::class) val kb: Int get() = 1 }
@get:Throws(X::class) var ltop: Int = 1
interface Ge<T> { @Throws(X::class) fun ge(t: T): T = t }
interface Gp<T> { val p: T }
