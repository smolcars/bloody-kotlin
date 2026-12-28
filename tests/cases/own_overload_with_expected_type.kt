// The program's function comes before the library's if its parameter's type makes the argument fit.
fun println(x: MutableList<Any>) { kotlin.io.println("own $x") }
fun <T : MutableList<Any>> print(x: T) { kotlin.io.println("own $x") }

fun main() {
    val yes = true
    val list = mutableListOf("variable")
    println(mutableListOf("call"))
    println(try { mutableListOf("try") } catch (e: Exception) { mutableListOf("catch") })
    println(when (yes) { true -> mutableListOf("when"); false -> mutableListOf("no") })
    println(when { yes -> mutableListOf("when else"); else -> mutableListOf("no") })
    println(if (yes) mutableListOf("if") else mutableListOf("no"))
    println(run { mutableListOf("lambda") })
    println(null ?: mutableListOf("elvis"))
    println(list)
    print(mutableListOf("bound"))
    print(try { mutableListOf("bound try") } catch (e: Exception) { mutableListOf("catch") })
    print("text\n")
}
