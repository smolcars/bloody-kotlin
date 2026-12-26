// The members a class delegates, as another module sees them: their JVM
// signatures, a value class's own value first, their modifiers and the
// most specific of the return types they inherit.
// FILE: lib/lib.kt
package lib

interface Named {
    val name: String
    var count: Int
    val String.tag: String
    fun greet(who: String, times: Int = 1): String
    fun String.wrap(): String
    fun all(vararg xs: String): Int
    infix fun with(x: Int): String
    operator fun plus(x: Int): String
    fun <T> same(x: T): T
    suspend fun later(x: Int): String
}

class Base : Named {
    override val name = "base"
    override var count = 1
    override val String.tag get() = "<$this>"
    override fun greet(who: String, times: Int) = "hi $who".repeat(times)
    override fun String.wrap() = "[$this]"
    override fun all(vararg xs: String) = xs.size
    override infix fun with(x: Int) = "with $x"
    override operator fun plus(x: Int) = "plus $x"
    override fun <T> same(x: T) = x
    override suspend fun later(x: Int) = "later $x"
}

@JvmInline value class V(val n: Named) : Named by n
@JvmInline value class G<T : Named>(val n: T) : Named by n
class C(val n: Named) : Named by n

@JvmInline value class Text(val s: String) : CharSequence by s, Comparable<String> by s
@JvmInline value class Items(val l: MutableList<String>) : MutableList<String> by l
@JvmInline value class Table(val m: MutableMap<String, Int>) : MutableMap<String, Int> by m
@JvmInline value class Entry(val e: MutableMap.MutableEntry<String, Int>) : MutableMap.MutableEntry<String, Int> by e

interface Wide { fun f(): Any; fun <T> g(x: T): Any? }
interface Narrow { fun f(): String; fun <T> g(x: T): T }
interface WideFirst : Wide, Narrow
interface NarrowFirst : Narrow, Wide
object Both : WideFirst, NarrowFirst { override fun f() = "f"; override fun <T> g(x: T) = x }
class W(x: WideFirst) : WideFirst by x
class N(x: NarrowFirst) : NarrowFirst by x
@JvmInline value class WV(val x: WideFirst) : WideFirst by x

class Closing(c: AutoCloseable) : AutoCloseable by c
class Order(c: Comparator<String>) : Comparator<String> by c

// FILE: Main.kt
import kotlin.coroutines.*
import lib.*

fun signatures(c: Class<*>) = c.getAnnotation(Metadata::class.java)!!.data2.filter { it.startsWith("(") }.sorted()

fun use(n: Named) {
    println(n.greet("a") + n.greet("b", 2) + n.all("x", "y") + (n with 1) + (n + 2) + n.same("s") + n.name)
    with(n) { println("q".wrap() + "q".tag) }
    n.count = 4
    println(n.count)
}

fun run(f: suspend () -> Any?) = f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it) })

fun main() {
    val b = Base()
    val v = V(b)
    println(v.greet("a") + v.greet("b", 2) + v.all("x", "y") + (v with 1) + (v + 2) + v.same("s") + v.name)
    with(v) { println("q".wrap() + "q".tag) }
    v.count = 3
    println(v.count)
    use(v)
    use(G(b))
    use(C(b))
    run { v.later(1) }
    run { G(b).later(2) }
    run { C(b).later(3) }

    val t = Text("text")
    println("${t.length}${t[1]}${t.subSequence(1, 3)}${t < "u"}${t.compareTo("text")}")
    val l = Items(mutableListOf("a", "b", "c"))
    val i = l.iterator()
    i.next()
    i.remove()
    l.add("d")
    l += "e"
    l.removeAt(0)
    l[0] = "z"
    println(l.joinToString() + l.size + ("z" in l) + l.indexOf("d"))
    val m = Table(mutableMapOf("a" to 1))
    m["b"] = 2
    println(m.getValue("a") + m["b"]!! + m.size)
    val e = Entry(m.entries.first())
    println(e.setValue(9).toString() + e.value + m["a"])

    println(W(Both).f().length + N(Both).f().length + WV(Both).f().length)
    println(W(Both).g("abc").length + N(Both).g("abc").length + WV(Both).g("abc").length)
    println((W(Both) as Wide).f().toString() + (N(Both) as Wide).f() + (WV(Both) as Wide).f())

    Closing { println("closed") }.use { }
    println(listOf("b", "a").sortedWith(Order(naturalOrder())))

    for (c in listOf(V::class.java, G::class.java, Text::class.java, Entry::class.java)) {
        println(c.simpleName)
        signatures(c).forEach { println("  $it") }
    }
    println(listOf(C::class.java, V::class.java).map { c -> c.declaredMethods.filter { it.isVarArgs }.map { it.name }.sorted() })
    for (f in listOf("getTag", "wrap")) {
        try {
            println(C::class.java.getMethod(f, String::class.java).invoke(C(b), null))
        } catch (e: java.lang.reflect.InvocationTargetException) {
            println(e.targetException is NullPointerException)
            println(e.targetException.message!!.substringBefore("."))
        }
    }
}
