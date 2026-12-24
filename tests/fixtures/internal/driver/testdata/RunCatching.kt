class Handler {
    fun message(block: () -> Unit): String = runCatching(block).exceptionOrNull()?.message.orEmpty()
    private companion object { const val DAY = 1 }
}
fun main() { check(Handler().message { error("bad") } == "bad") }
