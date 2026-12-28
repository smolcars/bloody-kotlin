private fun execute(done: (String) -> Unit) {
    fun done() { done("direct") }
    run { done() }
}
private fun use(callback: (Int) -> Unit) = callback(4)
private fun bind(changed: (String,Int) -> Unit) {
    fun changed(i: Int) { changed("ref",i) }
    use(::changed)
}
private suspend fun runWith(block: suspend (String.() -> Int)): Int = "abc".block()
fun main() {
    var seen = ""
    execute { seen = it }
    bind { s, i -> seen += s + i }
    check(seen == "directref4")
}
