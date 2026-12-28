// The errors of @JvmRecord classes, among them a property with a field of its own.
// MESSAGES: -jvm-target 17
interface Named { val name: String }
class Someone(override val name: String) : Named

@JvmRecord
data class Field(val x: Int) {
    val twice = x * 2
    val computed get() = x
    val lazily by lazy { x }
}

@JvmRecord
data class Changing(val x: Int, var y: Int)

@JvmRecord
class Plain(val x: Int)

@JvmRecord
data class Delegating(val someone: Someone) : Named by someone

@JvmRecord
data class Fine(val x: Int) {
    companion object {
        val zero = Fine(0)
    }
}

fun main() {
    println(Fine.zero)
}
