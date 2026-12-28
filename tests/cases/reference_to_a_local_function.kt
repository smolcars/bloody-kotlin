// CASE: as a listener
fun call(callback: () -> Unit) = callback()
fun onEvent(value: Int, listener: (Int) -> Unit) {
    fun listener() {
        listener(value)
    }
    call(::listener)
}
fun main() {
    var seen = 0
    onEvent(7) { seen = it }
    check(seen == 7)
}
// CASE: shadowed
var calls = 0
fun accept(callback: () -> Unit) = callback()
fun listener() { calls++ }
fun first(listener: (Int) -> Unit) = accept(::listener)
fun second(listener: () -> Unit) = accept(::listener)
class Target {
    fun member() { calls += 10 }
    fun event(member: (Int) -> Unit) = accept(::member)
}
fun main() {
    first { error("first") }
    check(calls == 1)
    second { error("second") }
    check(calls == 2)
    Target().event { error("event") }
    check(calls == 12)
}
// CASE: of another type
// REJECT: type mismatch
fun count(n: Int) = n
fun test(count: Int) {
    val callback: () -> Int = ::count
}
