// CASE: useless cast of uninferred receivers call
// NAMES:
// ONLY OURS: Main.kt:2:28: warning: USELESS_CAST
// OTHER COLUMNS: Main.kt:2:16
fun <T> foo2(): T = TODO()
val test = foo2().plus("") as String
// CASE: cast in an argument of a call on a nested implicit receiver
// NAMES:
class Q
class R { fun take(x: Int) {} }
fun f(a: Q, e: Any, i: Int) {
    with(a) { with(R()) { take(e as Int); e.inc(); take(i as Int) } }
}
// CASE: unreachable nothing operands
// NAMES: -Wextra
fun todo(): Nothing = throw Exception()
class K { fun baz(a: Any, b: Any) {}; val k: K get() = this }
fun t3(k: K) {
    k.baz(todo(), 1)
}
fun t5(k: K) {
    k.k.baz(todo(), 1)
}
fun t6(k: K) {
    k
        .baz(todo(), 1)
}
fun t7(k: K) {
    with(k) { baz(todo(), 1) }
}
fun t8() {
    todo().hashCode()
    todo().hashCode().toString()
}
