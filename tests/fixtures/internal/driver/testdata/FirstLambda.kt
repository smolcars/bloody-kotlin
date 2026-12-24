inline fun <T> remember(a: Any, b: Any, block: () -> T): T = block()
fun accept(change: (Int) -> Unit) = change(4)
fun use(flag: Boolean, notify: (Int) -> Unit) {
    val listener = remember(notify, flag) {
        if (flag) {
            {}
        } else {
            notify
        }
    }
    accept(listener)
}
fun main() {
    var sum = 0
    use(true) { sum += it }
    check(sum == 0)
    use(false) { sum += it }
    check(sum == 4)
}
