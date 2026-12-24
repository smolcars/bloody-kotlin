class Event(val tag: String, val value: Int)
fun read(e: Event?): Int = when (e?.tag) {
    Platform.TAG -> e.value
    else -> 0
}
fun main() {
    check(read(null) == 0)
    check(read(Event("ok", 2)) == 2)
}
