// FILE: lib/Dsl.kt
package builder
class Context<Sub: State, State: Any, Event: Any>
class Builder<S: Any, A: Any> {
    inline fun <reified Sub: S> inside(body: Context<Sub,S,A>.() -> Unit) = Context<Sub,S,A>().body()
}
open class Machine<S: Any, A: Any> {
    protected fun setup(body: Builder<S,A>.() -> Unit) = Builder<S,A>().body()
}
// FILE: Main.kt
// CASE: class
import builder.*
inline fun <S: Any, reified E: Any> Context<S,S,E>.eventName(): String = E::class.java.simpleName
class App: Machine<App.State, App.Event>() {
    sealed interface State
    sealed interface Event
    init { setup { inside { check(eventName()=="Event") } } }
}
fun main() { App() }
// CASE: type parameter
// REJECT: as reified type parameter
import builder.*
inline fun <S: Any, reified E: Any> Context<S,S,E>.eventName(): String = E::class.java.simpleName
class Generic<X: Any>: Machine<String,X>() {
    init { setup { inside { eventName() } } }
}
