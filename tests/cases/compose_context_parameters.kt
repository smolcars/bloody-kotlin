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

interface LocalHolder {
    context(c: String)
    @get:Composable val len: Int
}

class LocalHolderImpl : LocalHolder {
    context(c: String)
    @get:Composable override val len: Int get() = c.length
}

class LocalDelegatedWrap(d: DelegatedBig) : DelegatedBig by d

context(c: String)
val Int.next: Int get() = this + c.length

context(c: String)
@Composable fun readLocalHolder(h: LocalHolder) { println("localholder ${h.len}") }

context(c: String)
@Composable fun propChain(x: Int) {
    val v = x.next.next.next.next.next.next.next.next.next.next.next.next.next.next.next.next.next.next.next.next.next.next.next.next.next
    println("chain $v")
}

class OpHost(val tag: String) {
    operator fun V.plus(o: V) = "$tag:${n + o.n}"
    @Composable fun showOp(v: V) { println("host ${v + v}") }
}

class LabelHost(val tag: String) {
    context(c: String)
    fun String.label() = "$tag:$this:$c"
}

context(c: String)
@Composable fun LabelHost.showLabel() { println("label ${"x".label()}") }

@Composable fun Screen() {
    val s = shown.value
    println("screen")
    val r = remember { IntCtxRenderer() }
    val holder = remember { PropHolder() }
    val localHolder: LocalHolder = remember { LocalHolderImpl() }
    val openM = remember { OpenM() }
    val subOpen = remember { SubOpen() }
    val delegated = remember { LocalDelegatedWrap(DelegatedImpl()) }
    val libDelegated = remember { LibDelegatedWrap(DelegatedImpl()) }
    val gbp: GenericBigProp<String> = remember { StringBigProp() }
    val v = remember { V(2) }
    context(c: String)
    @Composable fun localShow(n: Int = 4) { println("local $c $n") }

    context(s) {
        show(1)
        forward(3)
        println("directprop $propLen")
        readPropOnly()
        readMemPropOnly(holder)
        readLocalHolder(localHolder)
        propChain(0)
        opPlus(v)
        opUnary(v)
        opIndex(v)
        opWhenIn(v)
        withCtxDefault()
        openM.f()
        subOpen.f()
        localShow()
        inlineShow { show(9) }
        delegated.many(1, 2, 3, 4, 5, 6, 7, 8, 9)
        println("delprop ${delegated.dProp}")
        libDelegated.many(1, 2, 3, 4, 5, 6, 7, 8, 9)
    }
    OpHost(s).showOp(v)
    context("same") {
        LabelHost(s).showLabel()
        show(2)
        with(M(7)) { "x".f(1, 2, 3, 4, 5, 6, 7) }
        with(openM) { "x".f11(1, 2, 3, 4, 5, 6, 7) }
        println("xy".bigProp)
        println("bigtop $bigTopProp")
        println("gbp ${gbp.p}")
    }
    context("same", 9) {
        with(openM) { "r".g() }
    }
    context(s.length) {
        r.render()
        r.render(6)
        ValCtxRenderer(3).render()
        ValCtxRenderer(3).render(7)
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

data class V(val n: Int)

context(c: String)
operator fun V.plus(o: V) = V(n + o.n + c.length)

context(c: String)
operator fun V.unaryMinus() = V(-n - c.length)

context(c: String)
operator fun V.get(i: Int) = n + i + c.length

context(c: String)
operator fun V.contains(k: Int) = k == c.length

context(c: String)
@Composable fun opPlus(v: V) { println("op+ ${(v + v).n}") }

context(c: String)
@Composable fun opUnary(v: V) { println("op- ${(-v).n}") }

context(c: String)
@Composable fun opIndex(v: V) { println("op[] ${v[1]}") }

context(c: String)
@Composable fun opWhenIn(v: V) { println("opin ${when (2) { in v -> "y"; else -> "n" }}") }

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

@JvmInline value class ValCtxRenderer(val v: Int) : CtxRenderer<Int> {
    context(c: Int)
    @Composable override fun render(n: Int) { println("valiface $v $c $n") }
}

interface DelegatedBig {
    context(c: String)
    @Composable fun many(a: Int, b: Int, c1: Int, d: Int, e: Int, f: Int, g: Int, h: Int, i: Int)

    context(c: String)
    @get:Composable val dProp: Int
}

class DelegatedImpl : DelegatedBig {
    context(c: String)
    @Composable override fun many(a: Int, b: Int, c1: Int, d: Int, e: Int, f: Int, g: Int, h: Int, i: Int) {
        println("del $c $a $i")
    }

    context(c: String)
    @get:Composable override val dProp: Int get() = c.length + 20
}

class LibDelegatedWrap(d: DelegatedBig) : DelegatedBig by d

interface GenericBigProp<T> {
    context(c1: String, c2: String, c3: String, c4: String, c5: String, c6: String, c7: String, c8: String, c9: String, c10: String)
    @get:Composable val p: T
}

class StringBigProp : GenericBigProp<String> {
    context(c1: String, c2: String, c3: String, c4: String, c5: String, c6: String, c7: String, c8: String, c9: String, c10: String)
    @get:Composable override val p: String get() = "$c1:${c10.length}"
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

context(c1: String, c2: String, c3: String, c4: String, c5: String, c6: String, c7: String, c8: String, c9: String, c10: String, c11: String)
@get:Composable val bigTopProp: Int get() = c1.length + c11.length
