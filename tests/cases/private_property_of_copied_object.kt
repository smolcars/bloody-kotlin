// FILE: lib/Lib.kt
package l

inline fun shared(crossinline b: () -> Int): Any = object {
    private var n = 2
    fun go(): Int { val f = { n += 1; n }; return f() + b() }
    override fun toString() = "${go()}"
}
// FILE: Main.kt
import l.*

inline fun copied(crossinline b: () -> Int): Any = object {
    private var n = 2
    private val s = "s"
    fun go(): Int { val f = { n += 1; n }; return f() + b() }
    override fun toString() = "${go()}${{ s }()}${object { private val m = 5; fun g() = { m + n + b() }() }.g()}"
}
inline fun <reified T> named(): Any = object {
    private val n = T::class.simpleName
    override fun toString() = { "$n" }()
}
fun plain(): Any = object {
    private val n = 7
    override fun toString() = { "$n" }()
}

fun main() {
    println(copied { 3 })
    println(copied { 4 }.toString() + copied { copied { 1 }.toString().length })
    println("${named<String>()}${named<Int>()}${plain()}")
    println("${shared { 5 }}${shared { 6 }}")
}
