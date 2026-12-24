import builder.*
inline fun <S: Any, reified E: Any> Context<S,S,E>.eventName(): String = E::class.java.simpleName
class App: Machine<App.State, App.Event>() {
    sealed interface State
    sealed interface Event
    init { setup { inside { check(eventName()=="Event") } } }
}
fun main() { App() }
