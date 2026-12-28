// FILE: lib/EnumLib.kt
package model

inline fun <reified T : Enum<T>> parse(default: T): (String) -> T = {
    try { enumValueOf<T>(it) } catch (_: IllegalArgumentException) { default }
}
inline fun <reified T : Enum<T>> entries(): () -> Array<T> = { enumValues<T>() }

// Each branch that gives a value of a `reified` type
inline fun <reified T : Enum<T>> ofIf(default: T, crossinline known: (String) -> Boolean): (String) -> T = { if (known(it)) enumValueOf<T>(it) else default }
inline fun <reified T : Enum<T>> ofNegatedIf(default: T): (String) -> T = { if (it.isEmpty()) default else enumValueOf<T>(it) }
inline fun <reified T : Enum<T>> ofWhen(default: T): (String) -> T = {
    when {
        it.isEmpty() -> default
        it.length > 2 -> enumValueOf<T>(it)
        else -> default
    }
}
inline fun <reified T : Enum<T>> ofElvis(default: T?): (String) -> T = { default ?: enumValueOf<T>(it) }
inline fun <reified T : Enum<T>> ofFinally(default: T): (String) -> T = {
    try { enumValueOf<T>(it) } catch (_: IllegalArgumentException) { default } finally { it.length }
}
interface Reader<T> { fun read(s: String): T }
inline fun <reified T : Enum<T>> ofObject(default: T): Reader<T> = object : Reader<T> {
    override fun read(s: String): T = if (s.isEmpty()) default else enumValueOf<T>(s)
}
inline fun <reified T : CharSequence> ofCast(default: T): (Any) -> T = { it as? T ?: default }
// FILE: Main.kt
import model.*

enum class State { START, END }
fun main() {
    val read = parse(State.START)
    check(read("END") == State.END)
    check(read("other") == State.START)
    check(entries<State>()().toList() == State.entries)
    println("${ofIf(State.START) { it == "END" }("END")} ${ofIf(State.START) { it == "END" }("other")}")
    println("${ofNegatedIf(State.START)("END")} ${ofWhen(State.START)("END")} ${ofWhen(State.END)("")}")
    println("${ofElvis<State>(null)("END")} ${ofElvis(State.START)("END")} ${ofFinally(State.START)("END")}")
    println("${ofObject(State.START).read("END")} ${ofCast("default")(5)} ${ofCast("default")("given")}")
}
