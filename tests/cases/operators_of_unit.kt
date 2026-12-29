// An operator that is an extension of `Unit` takes the object by its name, as in `Unit(3)` and `Unit += 3`
package app

import kotlin.coroutines.*

operator fun Unit.invoke(i: Int): Int = i + 1
operator fun Unit.plusAssign(i: Int) = println("$this $i")
suspend operator fun Unit.invoke(s: String): String = "$this $s"
inline operator fun Unit.invoke(i: Int, block: () -> Unit): Int { block(); return i }
operator fun Unit.get(i: Int): Int = i
operator fun Unit.inc(): Unit = this

class Host(val name: String) {
    operator fun Unit.invoke(b: Boolean): String = "$name $this $b"
    operator fun Unit.minusAssign(i: Int) = println("$name $this $i")
    fun all() {
        println(Unit(true))
        println(Unit(4))
        Unit -= 5
        Unit += 6
        println(Unit[7])
    }
}

object Named {
    fun Unit(i: Int): String = "function $i"
    fun call(): String = Unit(8)
}

class Own {
    object Unit { operator fun invoke(i: Int): String = "own $i"; operator fun plusAssign(i: Int) = println("own += $i") }
    fun call(): String { Unit += 9; return Unit(10) }
}

fun main() {
    println(Unit(3))
    Unit += 3
    println(Unit(11) { println("block") })
    suspend { Unit("suspended") }.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrNull()) })
    Host("host").all()
    println(Named.call())
    println(Own().call())
}
