// The program's function comes before the library's if its parameter's type makes the argument fit.
fun println(x: MutableList<Any>) { kotlin.io.println("own $x") }
fun <T : MutableList<Any>> print(x: T) { kotlin.io.println("own $x") }

fun with(x: MutableList<Any>, f: () -> Unit) { kotlin.io.println("own $x") }
fun <T> shown(x: T): T = x
fun listOf(x: MutableList<Any>) = "own $x"

class Box {
    operator fun <T> get(v: T): MutableList<T> = mutableListOf(v)
    operator fun <T> plus(v: T): MutableList<T> = mutableListOf(v)
    operator fun <T> rangeTo(v: T): MutableList<T> = mutableListOf(v)
}

fun lambdas(yes: Boolean, cached: MutableList<Any>?) {
    with(if (yes) try { mutableListOf("try") } catch (e: Exception) { mutableListOf("catch") } else mutableListOf("no")) { kotlin.io.println("library") }
    with(if (yes) cached ?: mutableListOf("elvis") else mutableListOf("no")) { kotlin.io.println("library") }
    with(when { yes -> if (cached == null) mutableListOf("nested") else mutableListOf("no"); else -> mutableListOf("no") }) { kotlin.io.println("library") }
    with(mutableListOf("call")) { kotlin.io.println("library") }
    with(if (yes) mutableListOf("if") else mutableListOf("no")) { kotlin.io.println("library") }
    kotlin.io.println(shown(listOf(if (yes) mutableListOf("argument") else mutableListOf("no"))))
    with((if (yes) mutableListOf("not null") else mutableListOf("no"))!!) { kotlin.io.println("library") }
    with(Box()["index"]) { kotlin.io.println("library") }
    with(mutableListOf("not null twice")!!!!) { kotlin.io.println("library") }
    with(Box().."range") { kotlin.io.println("library") }
    with(if (yes) Box() + "plus" else mutableListOf("no")) { kotlin.io.println("library") }
    with((Box() + "plus not null")!!) { kotlin.io.println("library") }
    with(Box()["index not null"]!!) { kotlin.io.println("library") }
    kotlin.io.println(shown(listOf(Box()["index"])))
    with("text") { kotlin.io.println("library $length") }
}

fun main() {
    lambdas(true, null)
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
    print(try { mutableListOf("try") } catch (e: Exception) { mutableListOf("catch") })
    print("text\n")
}
