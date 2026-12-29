// CASE: fields of a library's companion objects
// FILE: lib/L.kt
package lib
open class L {
    companion object {
        @JvmField val a = "a"
        @JvmField var b = 1
        const val C = "c"
        @JvmStatic val d = "d"
        val e = "e"
        lateinit var f: String
        @JvmField var wide = 1L
        @JvmField val list: List<String>? = listOf("x")
    }
}
interface I { companion object { @JvmField val a = "ia" } }
object O { @JvmField val a = "oa"; const val C = "oc"; @JvmStatic val d = "od" }
class N { companion object Named { @JvmField val a = "na"; @JvmField var b = 5 } }
enum class M { X; companion object { @JvmField val a = "ma" } }
// FILE: Main.kt
import lib.*
import lib.N.Named
import lib.L.Companion.a as imported

fun read() = L.Companion.a + L.a + L.Companion.C + L.Companion.d + L.Companion.e + imported + L.Companion.list!!.size
fun write(): String {
    L.Companion.b = 7
    L.Companion.b += 2
    val before = L.Companion.b++
    --L.Companion.b
    L.b--
    L.Companion.wide += 1
    L.Companion.wide++
    return "$before ${L.Companion.b} ${L.b} ${L.Companion.wide}"
}
fun others() = I.Companion.a + I.a + O.a + O.C + O.d + M.Companion.a + M.a
fun named(): String {
    N.Named.b++
    Named.b += 3
    return N.Named.a + Named.a + N.Named.b
}
fun ofValue(): String {
    val companion = L.Companion
    companion.b = 20
    return companion.a + companion.b + L.Companion.run { a + b } + L.let { it.a + it.b }
}
fun default(x: String = L.Companion.a) = x
class Header(val x: String = L.Companion.a)
inline fun inlined(f: () -> String = { L.Companion.a }) = f()
fun referenced(): String {
    val (a, b) = Pair(L.Companion::a, L.Companion::b)
    b.set(3)
    return a.get() + b.get()
}
fun late(): String {
    L.Companion.f = "f"
    return L.Companion.f + L.f
}
fun main() {
    for (line in listOf(read(), write(), others(), named(), ofValue(), default(), Header().x, inlined(), referenced(), late())) println(line)
}
// CASE: protected static members of a companion object in another package
// FILE: base/Base.kt
package base
open class Base {
    companion object {
        @JvmStatic protected val x = "x"
        @JvmStatic protected val lazily by lazy { "lazy" }
        @JvmStatic protected var y = 1
        @JvmStatic protected var wide = 1L
        @JvmStatic protected fun f(n: Int = 2) = "f$n"
        @JvmStatic protected fun many(a: Long, b: String?, vararg c: Double) = "$a$b${c.size}"
        @JvmStatic protected fun String.extended(n: Long) = this + n
        @JvmStatic protected var String.property
            get() = this + "?"
            set(value) { println("$this = $value") }
        @JvmStatic var limited = "limited"
            protected set
        @JvmStatic protected suspend fun later(a: String) = a
        @JvmStatic protected operator fun String.not() = "not $this"
        @JvmField protected val field = "field"
        protected const val CONSTANT = "constant"
    }
}
// FILE: Main.kt
import base.Base
import kotlin.coroutines.*

class Sub : Base() {
    val held by lazy { x + lazily + f() }
    fun direct(): String {
        y += 1
        y++
        wide += 2
        "p".property = "set"
        "p".property += "!"
        limited = "changed"
        limited += "!"
        return x + lazily + y + wide + f() + f(5) + many(1, null, 2.0, 3.0) + "e".extended(3) + "p".property + limited + !"n" + field + CONSTANT
    }
    fun named(): String {
        Base.y = 9
        Base.Companion.y -= 2
        return Base.x + Base.Companion.x + Base.f() + Base.Companion.f(8) + Base.y + Base.field + Base.CONSTANT
    }
    fun lambda(): String {
        val body = { y++; x + lazily + y + f() + f(5) + many(2, "b") + "e".extended(4) + "p".property + !"l" + CONSTANT }
        return body()
    }
    fun anonymous() = object : Any() {
        override fun toString(): String {
            y--
            return x + lazily + y + f() + many(3, "c", 1.0) + "e".extended(5) + "p".property
        }
    }.toString()
    inner class Inner { fun all() = x + lazily + y + f(3) }
    class Nested { fun all() = x + lazily + y + f(4) }
    internal inline fun inlined(body: () -> String) = x + f(6) + body() + y
    fun ofNull(a: String?) = a?.extended(6)
    fun branches(a: Int) = many(a.toLong(), if (a > 0) f(a) else try { f(7) } finally { y = 0 }, 1.0) + y
    suspend fun suspending() = later(later("later") + x)
    companion object { fun all() = x + lazily + y + f(5) }
}
fun main() {
    val sub = Sub()
    val coroutine = suspend { sub.suspending() }
    coroutine.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrThrow()) })
    val lines = listOf(
        sub.direct(), sub.held, sub.lambda(), sub.anonymous(), sub.Inner().all(), Sub.Nested().all(), Sub.all(), sub.inlined { "body" }, sub.named(), sub.ofNull("o"), sub.ofNull(null),
        sub.branches(1), sub.branches(0),
    )
    for (line in lines) println(line)
}
// CASE: the same of a library
// FILE: lib/Base.kt
package lib
open class Base {
    companion object {
        @JvmStatic protected val x = "x"
        @JvmStatic protected val lazily by lazy { "lazy" }
        @JvmStatic protected var y = 1
        @JvmStatic protected var wide = 1L
        @JvmStatic protected fun f(n: Int = 2) = "f$n"
        @JvmStatic protected fun many(a: Long, b: String?, vararg c: Double) = "$a$b${c.size}"
        @JvmStatic protected fun String.extended(n: Long) = this + n
        @JvmStatic protected var String.property
            get() = this + "?"
            set(value) { println("$this = $value") }
        @JvmStatic var limited = "limited"
            protected set
        @JvmStatic protected suspend fun later(a: String) = a
        @JvmStatic protected operator fun String.not() = "not $this"
        @JvmField protected val field = "field"
        protected const val CONSTANT = "constant"
    }
}
// FILE: Main.kt
import lib.Base
import kotlin.coroutines.*

class Sub : Base() {
    val held by lazy { x + lazily + f() }
    fun direct(): String {
        y += 1
        y++
        wide += 2
        "p".property = "set"
        "p".property += "!"
        limited = "changed"
        limited += "!"
        return x + lazily + y + wide + f() + f(5) + many(1, null, 2.0, 3.0) + "e".extended(3) + "p".property + limited + !"n" + field + CONSTANT
    }
    fun named(): String {
        Base.y = 9
        Base.Companion.y -= 2
        return Base.x + Base.Companion.x + Base.f() + Base.Companion.f(8) + Base.y + Base.field + Base.CONSTANT
    }
    fun lambda(): String {
        val body = { y++; x + lazily + y + f() + f(5) + many(2, "b") + "e".extended(4) + "p".property + !"l" + CONSTANT }
        return body()
    }
    fun anonymous() = object : Any() {
        override fun toString(): String {
            y--
            return x + lazily + y + f() + many(3, "c", 1.0) + "e".extended(5) + "p".property
        }
    }.toString()
    inner class Inner { fun all() = x + lazily + y + f(3) }
    class Nested { fun all() = x + lazily + y + f(4) }
    internal inline fun inlined(body: () -> String) = x + f(6) + body() + y
    fun ofNull(a: String?) = a?.extended(6)
    fun branches(a: Int) = many(a.toLong(), if (a > 0) f(a) else try { f(7) } finally { y = 0 }, 1.0) + y
    suspend fun suspending() = later(later("later") + x)
    companion object { fun all() = x + lazily + y + f(5) }
}
fun main() {
    val sub = Sub()
    val coroutine = suspend { sub.suspending() }
    coroutine.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrThrow()) })
    val lines = listOf(
        sub.direct(), sub.held, sub.lambda(), sub.anonymous(), sub.Inner().all(), Sub.Nested().all(), Sub.all(), sub.inlined { "body" }, sub.named(), sub.ofNull("o"), sub.ofNull(null),
        sub.branches(1), sub.branches(0),
    )
    for (line in lines) println(line)
}
