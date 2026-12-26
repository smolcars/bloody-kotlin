// PLUGIN: compose
import l.*
import kotlin.concurrent.atomics.*

// Which library classes Compose holds to be stable.
@OptIn(ExperimentalAtomicApi::class) class At { private val a = AtomicInt(0) }
@OptIn(ExperimentalAtomicApi::class) class At2(val a: AtomicBoolean, val l: AtomicLong)
@OptIn(ExperimentalAtomicApi::class) class At3(val a: AtomicReference<String>)
@OptIn(ExperimentalAtomicApi::class) class At4(val a: AtomicArray<String>, val i: AtomicIntArray)
class Th(val t: Throwable); class Cm(val c: Comparable<String>, val n: Number); class Rx(val r: Regex, val p: Pair<Int, String>, val q: Pair<Int, Th>)
class Sb(val s: StringBuilder); class Ls(val l: List<Int>); class Al(val l: ArrayList<Int>); class An(val a: Annotation); class En(val e: Enum<*>); class Cs(val c: CharSequence)
class Ex(val e: IllegalStateException); class Ran(val r: ClosedRange<Int>, val i: IntRange); class Dur(val d: kotlin.time.Duration); class Rs(val r: Result<Int>); class U(val u: UInt); class Lz(val l: Lazy<Int>)
class Uid(val u: kotlin.uuid.Uuid); class Job(val j: kotlinx.coroutines.Job); class Ato(val a: java.util.concurrent.atomic.AtomicInteger)
fun main() {
    for (c in listOf(At::class, At2::class, At3::class, At4::class, Th::class, Cm::class, Rx::class, Sb::class, Ls::class, Al::class, An::class, En::class, Cs::class, Ex::class, Ran::class, Dur::class, Rs::class, U::class, Lz::class, Uid::class, Job::class, Ato::class, LibAt::class))
        println(c.simpleName + " " + try { c.java.getDeclaredField("\$stable").apply { isAccessible = true }.get(null) } catch (e: Throwable) { e.javaClass.simpleName + (e.cause?.message ?: e.message) })
}
// FILE: lib/L.kt
package l
import kotlin.concurrent.atomics.*
@OptIn(ExperimentalAtomicApi::class) class LibAt(val a: AtomicInt, val b: AtomicReference<String>)
