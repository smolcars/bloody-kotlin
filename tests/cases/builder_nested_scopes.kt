// A state machine's builder: its type parameters come from the type
// arguments and the states in the lambdas of nested scopes.
import kotlin.reflect.KClass
class B<S : Any, E : Any> {
    val log = mutableListOf<String>()
    fun <C : S> initial(state: C, init: SB<C, S, E>.() -> Unit) { log += "i"; SB<C, S, E>().init() }
    inline fun <reified C : S> state(noinline init: SB<C, S, E>.() -> Unit) { log += C::class.simpleName!!; SB<C, S, E>().init() }
    inline fun <reified C : S> fin(noinline init: SB<C, S, E>.() -> Unit = {}) { log += C::class.simpleName!! }
}
class SB<C : S, S : Any, E : Any> {
    inline fun <reified X : E> transition(noinline f: (C, X) -> S) { println(X::class.simpleName) }
}
class M<S : Any, E : Any>(val b: B<S, E>) { fun process(e: E) { println(e) } ; var s: S? = null }
fun <S : Any, E : Any> machine(init: B<S, E>.() -> Unit): M<S, E> = M(B<S, E>().apply(init))
sealed interface St { data object I : St; data object L : St; data object D : St }
sealed interface Ev { data object A : Ev; data object Z : Ev }
class Direct<S : Any, E : Any> { inline fun <reified X : E> go(noinline f: () -> S) { println(X::class.simpleName) } }
fun <S : Any, E : Any> direct(init: Direct<S, E>.() -> Unit): Pair<S?, E?> { Direct<S, E>().init(); return null to null }
fun main() {
    val m = machine {
        initial(St.I) { transition<Ev.A> { _, _ -> St.L } }
        state<St.L> { transition<Ev.Z> { c, e -> println("$c $e"); St.D } }
        fin<St.D>()
    }
    println(m.b.log)
    m.process(Ev.A); m.process(Ev.Z); m.s = St.D
    val typed: M<St.D, Ev.Z> = machine { fin<St.D>(); initial(St.D) { transition<Ev.Z> { c, e -> println(e); c } } }
    typed.process(Ev.Z)
    val p: Pair<St?, Ev?> = direct { go<Ev.A> { St.L } }
    println(p)
}
