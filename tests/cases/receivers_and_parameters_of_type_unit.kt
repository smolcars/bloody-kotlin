// `Unit` is an object as a receiver, a parameter and a context argument: in lambdas, local and inline functions, operators, `tailrec`
// functions and what `@JvmOverloads` adds.
package app

import kotlin.Unit as U
import kotlin.coroutines.*

fun interface TakesUnit { fun f(u: U): Int }
fun interface GivesNullable { fun f(u: U, v: U?): U? }

class Overloads @JvmOverloads constructor(val u: U, val a: Int = 1, val b: U = U, val c: String = "c") {
    @JvmOverloads fun member(u: U, a: Int = 2, b: U = U): String = "$u $a $b"
    @JvmOverloads fun U.extension(a: Int = 3, u: U = this): String = "$this $a $u"
    fun call(): String = U.extension() + U.extension(4) + U.extension(4, U)
}
@JvmOverloads fun U.topLevel(a: Int = 5, u: U = this): String = "$this $a $u"

inline fun U.copied(a: Int): Int { println(this); return a }
inline fun U.copied(a: U, block: U.(U) -> U): U { println("$this $a"); return block(a) }
context(u: U) inline fun copiedWithContext(a: Int): Int { println(u); return a }
context(u: U, i: Int) inline fun U.copiedWithBoth(a: Int = i): Int { println("$u $this"); return a }
class Host(val name: String) {
    inline fun U.member(a: Int): String = "$name $this $a"
    fun U.plain(a: Int): String = "$name $this $a"
    fun U?.nullable(a: Int): String = "$name $this $a"
    var U.property: Int
        get() = name.length
        set(value) { println("$name $this $value") }
    inline var U.inlined: Int
        get() = name.length
        set(value) { println("$name $this $value") }
    fun all(v: U?) {
        println(U.member(1) + U.plain(2) + U.nullable(3) + null.nullable(4) + v?.member(5) + v?.plain(6))
        U.property += 3
        U.property++
        U.inlined += 4
        println(U.inlined++)
        v?.property = 7
        v?.inlined = 8
    }
}
operator fun U.invoke(i: Int): Int = i + 1
operator fun U.plus(u: U): String = "$this + $u"
operator fun U.unaryMinus(): String = "-$this"
operator fun U.get(i: Int): String = "$this[$i]"
operator fun U.contains(i: Int): Boolean = i == 3
operator fun U.iterator(): Iterator<Int> = listOf(1, 2).iterator()
operator fun U.component1(): Int = 11
operator fun U.component2(): U = this
var U.top: Int
    get() = 6
    set(value) { println("$this $value") }
inline var U.topInlined: Int
    get() = 7
    set(value) { println("$this $value") }

tailrec fun U.repeated(n: Int): String = if (n == 0) "end $this" else U.repeated(n - 1)

operator fun U.getValue(owner: Any?, property: Any?): Int = 12
operator fun U.setValue(owner: Any?, property: Any?, value: Int) = println("$this $value")
fun U.captured(u: U, i: Int): List<() -> Any?> {
    fun local() = "local $this $u $i"
    val changed: U
    changed = u
    return listOf({ "$this $u $i" }, { println(u) }, ::local, object : () -> Any? { override fun invoke() = "object $u ${this@captured} $changed" }, { listOf(u, this).map { v -> { "$v" }() } })
}
inline fun U.copiedWithCapture(u: U): () -> String = { "copy of $this $u" }
fun U.suspended(u: U): suspend () -> String = { "suspended $this $u" }
@Target(AnnotationTarget.PROPERTY) annotation class Marked
@Marked val U.marked: Int get() = 1

fun main() {
    println(TakesUnit { println(it); 1 }.f(U))
    println(TakesUnit { 2 }.f(U))
    println(GivesNullable { u, v -> println("$u $v"); v }.f(U, null))
    println(Overloads(U).c + Overloads(U, 2).c + Overloads(U, 3, U).c + Overloads(U).call())
    println(Overloads(U).member(U) + Overloads(U).member(U, 3) + U.topLevel() + U.topLevel(6))
    for (c in Overloads::class.java.constructors.map { it.toString() }.sorted()) println(c)
    for (m in Overloads::class.java.declaredMethods.map { it.toString() }.sorted()) println(m)
    println(U.copied(2))
    println(U.copied(U) { println("$this $it"); it })
    with(U) { println(copiedWithContext(3)) }
    with(9) { with(U) { println(copiedWithBoth()); println(copiedWithBoth(5)) } }
    Host("host").all(U)
    Host("host").all(null)
    println(U(3))
    println(U + U)
    println(-U)
    println(U[4])
    println(3 in U)
    for (i in U) println(i)
    val (one, two) = U
    println("$one $two")
    U.top += 1
    U.top++
    U.topInlined += 1
    println(U.topInlined++)
    println(U.repeated(3))
    fun U.local(): Int { println(this); return 1 }
    fun U.localWithDefault(a: Int, u: U = this, b: Int = 3): Int { println("$this $a $u $b"); return b }
    println(U.local())
    println(U.localWithDefault(1) + U.localWithDefault(1, U, 5))
    val v: U? = U
    println(v?.local())
    println(v?.copied(8))
    println(U.marked)
    val read by U
    var written by U
    written = read + 1
    val later = { written += 2; read }
    println(later())
    for (f in U.captured(U, 13)) println(f())
    println(U.copiedWithCapture(U)())
    U.suspended(U).startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrNull()) })
    println(Class.forName("app.MainKt").declaredMethods.filter { "marked" in it.name || "topLevel" in it.name }.map { it.toString() }.sorted())
}
