// A `lateinit` variable of type `Unit` can be unset, and a lambda or an object that uses a `Unit` of the code around it is a new one each time.
// CASE: lateinit
// FILE: Main.kt
import kotlin.Unit
import kotlin.Unit as U

class Host {
    lateinit var plain: Unit
    lateinit var renamed: U
    private lateinit var hidden: Unit
    fun isSet() = listOf(::plain.isInitialized, ::renamed.isInitialized, ::hidden.isInitialized, { ::hidden.isInitialized }())
    fun set() { plain = Unit; renamed = println("renamed"); hidden = U }
}
lateinit var top: Unit
fun shown(read: () -> Any?) = println(try { read() } catch (e: UninitializedPropertyAccessException) { "unset" })
fun take(u: Unit) = println("took $u")
fun main() {
    lateinit var plain: Unit
    lateinit var renamed: U
    lateinit var direct: Unit
    try { println(direct) } catch (e: UninitializedPropertyAccessException) { println("unset") }
    try { take(direct) } catch (e: UninitializedPropertyAccessException) { println("unset") }
    direct = println("direct")
    println(direct)
    take(direct)
    val u: Unit = direct
    println(u == direct)
    shown { plain }
    shown { renamed }
    plain = Unit
    run { renamed = println("in run") }
    shown { plain }
    shown { renamed }
    val change = { plain = println("in lambda"); plain }
    println(change())
    val host = Host()
    println(host.isSet())
    shown { host.plain }
    host.set()
    println(host.isSet())
    shown { host.renamed }
    println(::top.isInitialized)
    top = Unit
    println(::top.isInitialized)
}
// CASE: lambdas and objects that use one
// FILE: Main.kt
import kotlin.Unit
import kotlin.Unit as U
import kotlin.coroutines.*

fun interface Shown { fun shown(): String }
fun parameter(u: Unit): () -> String = { "$u" }
fun renamed(u: U): () -> String = { "$u" }
fun Unit.receiver(): () -> String = { "$this" }
fun local(): () -> String { val u = println("local"); return { "$u" } }
fun changed(): () -> String { var u = Unit; val change = { u = println("changed") }; change(); return { "$u" } }
fun converted(u: Unit) = Runnable { println(u) }
fun ofInterface(u: Unit) = Shown { "$u" }
fun suspended(u: Unit): suspend () -> String = { "$u" }
fun reference(u: Unit): () -> String = u::toString
fun nested(u: Unit): () -> () -> String = { { "$u" } }
fun anObject(u: Unit): Any = object { override fun toString() = "$u" }
fun localClass(u: Unit): Any {
    class Local(val i: Int) {
        constructor() : this(1)
        inner class Inner { override fun toString() = "$u $i" }
    }
    return Local().Inner()
}
fun localFunction(u: Unit): () -> String {
    fun local(i: Int = 1): String = if (i == 0) "$u" else local(i - 1)
    return { local() }
}
inline fun copied(u: Unit, crossinline shown: (Unit) -> String): () -> String = { shown(u) + u }
fun nothing(): () -> String = { "nothing" }
fun <T> both(make: () -> T) = make() === make()
fun main() {
    println(listOf(both { parameter(Unit) }, both { renamed(U) }, both { Unit.receiver() }, both { local() }, both { changed() }))
    println(listOf(both { converted(Unit) }, both { ofInterface(Unit) }, both { suspended(Unit) }, both { reference(Unit) }))
    println(listOf(both { nested(Unit)() }, both { anObject(Unit) }, both { localFunction(Unit) }, both { copied(Unit) { "$it" } }, both { nothing() }))
    println(listOf(parameter(Unit)(), renamed(U)(), Unit.receiver()(), local()(), changed()(), ofInterface(Unit).shown(), reference(Unit)(), nested(Unit)()()))
    println(listOf(anObject(Unit), localClass(Unit), localFunction(Unit)(), (copied(Unit) { "$it" })()))
    converted(Unit).run()
    suspended(Unit).startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrNull()) })
}
// CASE: Unit isn't a variable
// NAMES:
// FILE: Main.kt
import kotlin.Unit
import kotlin.Unit as U
fun a() { Unit = 3 }
fun b() { Unit++ }
fun c() { U = 3 }
fun d() { --U }
fun e() { Unit = Unit }
fun main() {}
