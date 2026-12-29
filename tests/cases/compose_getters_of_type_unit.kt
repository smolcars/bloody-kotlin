// PLUGIN: compose
// JAVA: compose/java
// Composable getters of type Unit, which return the object from a restart group too.
import androidx.compose.runtime.*
import kotlinx.coroutines.*

@Composable fun Text(s: String) = println(s)
val a: Unit @Composable get() { Text("a") }
val b: Unit @Composable get() = Text("b")
val c: Unit @Composable get() { if (currentComposer.inserting) return; Text("c") }
val String.d: Unit @Composable get() { Text("d$this"); return Unit }
inline val e: Unit @Composable get() { Text("e") }
class C(val n: Int) { val f: Unit @Composable get() { Text("f$n") } }
interface I { val g: Unit @Composable get() { Text("g") }; val h: Unit @Composable get; val String.i: Unit @Composable get }
class J : I { override val h: Unit @Composable get() { Text("h") }; override val String.i: Unit @Composable get() { Text("i$this") } }
class K(j: I) : I by j { fun k(s: String) = @Composable { s.i } }
interface G<T> { val v: T @Composable get }
class H : G<Unit> { override val v: Unit @Composable get() { Text("v") } }

@Composable fun Screen() {
    println(a); println(b); println(c); println("x".d); println(e); println(C(1).f)
    println(J().g); println(J().h); println(K(J()).g); println(K(J()).h); K(J()).k("y")()
    println(H().v); println((H() as G<*>).v)
    a; b; val z = a; println(z)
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
