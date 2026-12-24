import builder.*
inline fun <S: Any, reified E: Any> Context<S,S,E>.eventName(): String = E::class.java.simpleName
class Generic<X: Any>: Machine<String,X>() {
    init { setup { inside { eventName() } } }
}
