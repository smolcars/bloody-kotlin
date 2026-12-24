package builder
class Context<Sub: State, State: Any, Event: Any>
class Builder<S: Any, A: Any> {
    inline fun <reified Sub: S> inside(body: Context<Sub,S,A>.() -> Unit) = Context<Sub,S,A>().body()
}
open class Machine<S: Any, A: Any> {
    protected fun setup(body: Builder<S,A>.() -> Unit) = Builder<S,A>().body()
}
