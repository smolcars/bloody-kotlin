fun interface Maker<T> { fun make(x: Int): T }
fun printed(x: Int) { println("printed $x") }
fun <T> made(maker: Maker<T>) { maker.make(1) }

fun main() {
    java.util.concurrent.Callable<Unit> { println("callable") }.call()
    java.util.function.Supplier<Unit> { }.get()
    java.util.HashMap<String, Unit>().computeIfAbsent("key") { println(it) }
    Maker<Unit> { println("maker $it") }.make(2)
    Maker<Unit>(::printed).make(3)
    made { println("made $it") }
    made(::printed)
}
