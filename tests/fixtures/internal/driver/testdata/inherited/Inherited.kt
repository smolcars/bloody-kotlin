fun main() {
    var answer = 0
    val callback = object : Events.Callback() {
        override fun dismissed(@Reason reason: Int) { answer = reason }
    }
    callback.dismissed(42)
    check(answer == 42)
}
