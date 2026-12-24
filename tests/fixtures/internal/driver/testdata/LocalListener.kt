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
