// KNOWN BUG: ours then jetbrains: VerifyError
// The lambda of parse has a stack map that says Object where its method returns the enum.
// FILE: lib/EnumLib.kt
package model

inline fun <reified T : Enum<T>> parse(default: T): (String) -> T = {
    try { enumValueOf<T>(it) } catch (_: IllegalArgumentException) { default }
}
inline fun <reified T : Enum<T>> entries(): () -> Array<T> = { enumValues<T>() }
// FILE: Main.kt
import model.parse
import model.entries

enum class State { START, END }
fun main() {
    val read = parse(State.START)
    check(read("END") == State.END)
    check(read("other") == State.START)
    check(entries<State>()().toList() == State.entries)
}
