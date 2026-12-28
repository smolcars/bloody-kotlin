// Windows and most Macs keep one file of two whose names differ only in case, so the numbers have to differ.
val top = object : Any() {}
val TOP = object : Any() {}

class K {
    fun make(): List<Any> {
        val a = object : Any() {}
        val A = object : Any() {}
        val x: suspend () -> Unit = { println("x") }
        val X: suspend () -> Unit = { println("X") }
        return listOf(a, A, x, X)
    }
    fun Make(): List<Any> {
        val a = object : Any() {}
        return listOf(a)
    }
}

fun main() {
    for (x in listOf(top, TOP) + K().make() + K().Make()) println(x.javaClass.name)
}
