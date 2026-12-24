private var count = 0
private fun choose() { count++ }
private fun show(): String { count++; return "shown" }
private fun listen(body: () -> Unit) = body()
private fun emit(key: String?) {
    listen { key?.let { show() } ?: choose() }
}
fun main() {
    emit(null)
    emit("key")
    check(count == 2)
}
