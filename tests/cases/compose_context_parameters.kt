// WRONG CLASSES: has no line numbers
// PLUGIN: compose
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.*
import l.*

// Composable functions and getters with context parameters track changes of the context
// arguments, count them in $changed, and pass them through ComposeDefaultImpls.
val shown = mutableStateOf("a")

class SubOpen : OpenM() {
    context(c: String)
    @Composable override fun f(n: Int) {
        super.f(n)
        println("sub $c $n")
    }
}

@Composable fun Screen() {
    val s = shown.value
    println("screen")
    val r = remember { IntCtxRenderer() }
    val holder = remember { PropHolder() }
    val openM = remember { OpenM() }
    val subOpen = remember { SubOpen() }
    context(c: String)
    @Composable fun localShow(n: Int = 4) { println("local $c $n") }

    context(s) {
        show(1)
        forward(3)
        readPropOnly()
        readMemPropOnly(holder)
        withCtxDefault()
        openM.f()
        subOpen.f()
        localShow()
        inlineShow { show(9) }
    }
    context("same") {
        show(2)
        with(M(7)) { "x".f(1, 2, 3, 4, 5, 6, 7) }
        with(openM) { "x".f11(1, 2, 3, 4, 5, 6, 7) }
        println("xy".bigProp)
    }
    context("same", 9) {
        with(openM) { "r".g() }
    }
    context(s.length) {
        r.render()
        r.render(6)
    }
    context(42) {
        r.render()
    }
    context(Ctx(11)) {
        OpenVal().show()
        OpenVal().greet()
        ValMember(5).show()
    }
}

class Nodes : AbstractApplier<Unit>(Unit) {
    override fun insertTopDown(index: Int, instance: Unit) {}
    override fun insertBottomUp(index: Int, instance: Unit) {}
    override fun remove(index: Int, count: Int) {}
    override fun move(from: Int, to: Int, count: Int) {}
    override fun onClear() {}
}

fun main() = runBlocking {
    val clock = BroadcastFrameClock()
    withContext(clock) {
        val recomposer = Recomposer(coroutineContext)
        val job = launch { recomposer.runRecomposeAndApplyChanges() }
        val comp = Composition(Nodes(), recomposer)
        comp.setContent { Screen() }
        for (v in listOf("bb", "bb", "ccc")) {
            shown.value = v
            Snapshot.sendApplyNotifications()
            repeat(5) { yield(); clock.sendFrame(0); yield() }
        }
        recomposer.cancel()
        job.join()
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

context(c: String)
@Composable fun show(n: Int) { println("show $c $n") }

context(c: String)
@Composable fun forward(n: Int) { show(n) }

context(c: String)
@get:Composable val propLen: Int get() = c.length

class PropHolder {
    context(c: String)
    @get:Composable val memLen: Int get() = c.length + 10
}

context(c: String)
@Composable fun readPropOnly() { println("prop $propLen") }

context(c: String)
@Composable fun readMemPropOnly(h: PropHolder) { println("memprop ${h.memLen}") }

context(c: String)
@Composable fun withCtxDefault(x: String = "[$c]") { println("def $x") }

context(c: String)
@Composable inline fun inlineShow(block: @Composable () -> Unit) {
    println("inl $c")
    block()
}

class M(val s: Int) {
    context(q: String)
    @Composable fun String.f(a: Int, b: Int, c: Int, d: Int, e: Int, f: Int, g: Int, h: Int = 8) {
        println("$q $this $s $a $h")
    }
}

open class OpenM {
    context(c: String)
    @Composable open fun f(n: Int = 3) { println("open $c $n") }

    context(c1: String, c2: Int)
    @Composable open fun String.g(a: Int = 1, b: String = "x") {
        println("openExt $c1 $c2 $this $a $b")
    }

    context(q: String)
    @Composable open fun String.f11(a: Int, b: Int, c: Int, d: Int, e: Int, f: Int, g: Int, h: Int = 8) {
        println("open11 $q $this $a $h")
    }
}

interface CtxRenderer<T> {
    context(c: T)
    @Composable fun render(n: Int = 5)
}

class IntCtxRenderer : CtxRenderer<Int> {
    context(c: Int)
    @Composable override fun render(n: Int) { println("iface $c $n") }
}

@JvmInline value class Box(val x: Int)
@JvmInline value class Name(val s: String)
@JvmInline value class Ctx(val v: Int)

open class OpenVal {
    context(c: Ctx)
    @Composable open fun show(b: Box = Box(9)) { println("val ${c.v} ${b.x}") }

    context(c: Ctx)
    @Composable open fun greet(n: Name = Name("hi")) { println("compat ${c.v} ${n.s}") }
}

@JvmInline value class ValMember(val v: Int) {
    context(c: Ctx)
    @Composable fun show(n: Int = 2) { println("valmem ${c.v} $v $n") }
}

context(c1: String, c2: String, c3: String, c4: String, c5: String, c6: String, c7: String, c8: String, c9: String, c10: String)
@get:Composable val String.bigProp: Int get() = c1.length + this.length
