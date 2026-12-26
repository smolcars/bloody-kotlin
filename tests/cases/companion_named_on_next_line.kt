// The word after companion object is its name, also on the next line, and
// also if it is a modifier: private fun f() below is public.
class Fun {
    companion object
    private fun f() = 1
}
class Data {
    companion object // comment

    data class D(val x: Int)
}
class Init {
    companion object
    init { val z = 1 }
}
class Other {
    private companion object
    Named : Runnable { override fun run() { println("run") } }
    fun go() = run()
}
class Twice {
    companion object
    companion
}
class Ends {
    companion object;
    private val x = 3
    fun f() = x
}
class Annotated {
    companion object
    @Suppress("x") fun f() = 4
}
class Before {
    companion object

    val x = 5
}

fun main() {
    println("${Fun().f()} ${Fun.private::class.java.name} ${Fun::class.java.declaredFields.map { it.name }}")
    println("${Data.D(2) == Data.D(2)} ${Data.data::class.java.name} ${Init.init::class.java.name} ${Twice.companion::class.java.name}")
    Other().go()
    println("${Ends().f()} ${Annotated().f()} ${Before().x}")
    for (c in listOf(Ends.Companion, Annotated.Companion, Before.Companion)) println(c::class.java.name)
}
