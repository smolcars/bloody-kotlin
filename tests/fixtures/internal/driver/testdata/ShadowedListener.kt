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
