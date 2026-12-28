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

class References {
    val p = 1
    val q = 2
    fun a() = ::p
    fun A() = ::q
}

class Inline {
    inline fun foo(): () -> String { val s = "foo"; return { s } }
    inline fun Foo(): () -> String { val s = "Foo"; return { s } }
    inline fun bar() = java.util.function.Supplier { "bar" }
    inline fun Bar(): Any = object : Any() { override fun toString() = "Bar" }
}

fun main() {
    val references = listOf(References().a(), References().A())
    for (x in listOf(top, TOP) + K().make() + K().Make() + references) println(x.javaClass.name)
    println(references.map { it.get() })
    println(listOf(Inline().foo()(), Inline().Foo()(), Inline().bar().get(), Inline().Bar()))
}
