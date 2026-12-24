import kotlin.properties.Delegates
class State {
    private var value by Delegates.observable<Result<String>?>(null) { _,_,_ -> }
    fun save(text: String) { value = Result.success(text) }
    fun read() = value?.getOrThrow()
    var plain: Result<Int>? = null
}
fun main() {
    check(State::class.java.declaredMethods.any { it.name == "setPlain" })
    val obj = State()
    obj.save("saved")
    check(obj.read() == "saved")
    obj.plain = Result.success(1)
    check(obj.plain?.getOrThrow() == 1)
}
