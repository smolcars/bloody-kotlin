// WRONG CLASSES: has no line numbers
// PLUGIN: compose
import androidx.compose.runtime.*
import kotlinx.coroutines.*
import l.*

// Library functions that take a value class unboxed before one that is boxed, and the Composer and its ints after both.
@Composable fun Screen() {
    plain(Size(1f), Size(2f))
    plain(Size(1f), null)
    between("a", Size(1f), 2, Size(3f), "b")
    defaults("a")
    defaults("a", Size(3f))
    defaults("a", lift = null)
    image("a", size = Size(28f), label = null)
    wide(Id(1), Id(2), Ratio(3.0), null, 4L)
    many(Size(1f), n = 2, last = Size(3f), end = null)
    many(Size(1f), Id(2), null)
    Size(0f).on(Size(1f), Size(2f), null)
    Id(0).on(Id(1), null)
    Shape().member(Size(1f))
    Open().member(Size(1f), null)
    println(pick(Size(1f), null))
    bounded(Size(1f))
    bounded(Size(1f), Size(2f), null)
    boundedText(Name("a"), last = Name("b"))
}
class Nodes : AbstractApplier<Unit>(Unit) {
    override fun insertTopDown(index: Int, instance: Unit) {}
    override fun insertBottomUp(index: Int, instance: Unit) {}
    override fun remove(index: Int, count: Int) {}
    override fun move(from: Int, to: Int, count: Int) {}
    override fun onClear() {}
}
fun main() = runBlocking {
    withContext(BroadcastFrameClock()) {
        val recomposer = Recomposer(coroutineContext)
        val job = launch { recomposer.runRecomposeAndApplyChanges() }
        Composition(Nodes(), recomposer).setContent { Screen() }
        recomposer.cancel(); job.join()
    }
}
// FILE: android/os/Looper.kt
package android.os
class Looper { fun getThread() = Thread.currentThread(); companion object { private val main = Looper(); @JvmStatic fun getMainLooper() = main } }
interface Parcelable { interface Creator<T>; interface ClassLoaderCreator<T> : Creator<T> }
object Trace { @JvmStatic fun beginSection(s: String) {}; @JvmStatic fun endSection() {} }
// FILE: lib/Lib.kt
package l
import androidx.compose.runtime.*
@JvmInline value class Size(val value: Float) { operator fun div(n: Int) = Size(value / n) }
@JvmInline value class Id(val value: Long)
@JvmInline value class Ratio(val value: Double)
@Composable fun plain(size: Size, lift: Size?) { println("$size $lift") }
@Composable fun between(a: String, size: Size, n: Int, lift: Size?, b: String) { println("$a $size $n $lift $b") }
@Composable fun defaults(name: String, size: Size = Size(1f), lift: Size? = Size(2f)) { println("$name $size $lift") }
@Composable fun image(name: String, size: Size = Size(56f), request: Size = size, corner: Size? = size / 14, lift: Size? = Size(2f), label: String? = "x") {
    println("$name $size $request $corner $lift $label")
}
@Composable fun wide(id: Id, other: Id?, ratio: Ratio, second: Ratio?, n: Long) { println("$id $other $ratio $second $n") }
@Composable fun many(size: Size, id: Id = Id(1), lift: Size? = size, n: Int = 4, a: Size = size, b: Size? = a, c: Id = id, d: Id? = null, e: Int = 9, f: Ratio = Ratio(1.0), g: Ratio? = f, last: Size = size, end: Size? = last) {
    println("$size $id $lift $n $a $b $c $d $e $f $g $last $end")
}
@Composable fun Size.on(a: Size, b: Size, c: Size?) { println("$this $a $b $c") }
@Composable fun Id.on(a: Id, b: Id?) { println("$this $a $b") }
class Shape { @Composable fun member(size: Size, other: Size = size, lift: Size? = size) { println("$size $other $lift") } }
open class Open { @Composable open fun member(size: Size, lift: Size?, other: Size? = lift) { println("$size $lift $other") } }
@Composable fun pick(size: Size, lift: Size?): Size = lift ?: size
@JvmInline value class Name(val value: String)
// The Compose plugin takes these with default values as nullable, so that some come boxed.
@Composable fun <T : Size> bounded(size: T, other: T = size, lift: Size? = size) { println(size); println(other); println(lift) }
@Composable fun <T : Name> boundedText(name: T, other: T = name, last: T = other) { println(name); println(other); println(last) }
