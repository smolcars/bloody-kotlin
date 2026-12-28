// @Suppress allows a function that has the JVM signature of an inherited one, which it then overrides on the JVM.
open class B {
    open val s: String get() = "inherited"
    open val t: String get() = "inherited"
}

class Function : B() {
    @Suppress("ACCIDENTAL_OVERRIDE")
    fun getS(): String = "function"
}

@Suppress("ACCIDENTAL_OVERRIDE")
class Class : B() {
    fun getS(): String = "class"
    fun getT(): String = "class"
}

fun main() {
    println(Function().getS() + " " + Class().getS() + " " + Class().getT())
    println(listOf<B>(B(), Function(), Class()).map { it.s + " " + it.t })
}
