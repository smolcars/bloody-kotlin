// PLUGIN: compose
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.*

// The lambda of a library's inline function suspends, and the function or its caller reads variables again afterwards.
class Resource(val name: String) : AutoCloseable { override fun close() { println("close $name"); if (name == "bad") throw IllegalStateException("close") } }
suspend fun <T> later(value: T): T { delay(1); return value }

suspend fun maps(names: List<String>): String {
    var count = 0
    val sizes = names.map { val at = count++; later(it.length) + at }
    val kept = names.filter { later(it != "b") }.map { name -> names.filter { it != name }.map { later(it + name) } }
    val indexed = names.mapIndexedNotNull { i, s -> if (later(i) > 0) s + later(i) else null }
    return "$count $sizes $kept $indexed ${names.associateWith { later(it.length * 2L) }} ${names.groupBy { later(it.length % 2) }} ${names.sumOf { later(it.length / 2.0) }}"
}
suspend fun loops(names: List<String>): String {
    var text = ""
    val shouted = names.map { "$it!" }
    names.forEach { val before = text; text += later(it); println("$before $text") }
    names.forEachIndexed { i, s -> if (s == "b") return@forEachIndexed; text += later(i) }
    names.zip(shouted).forEach { (a, b) -> text += later(a) + b }
    repeat(3) { i -> val long = i * 5L; later(i); text += long }
    mapOf("k" to 1, "l" to 2).forEach { (k, v) -> text += later(k) + v }
    return text + names.fold(0) { sum, s -> sum + later(s.length) } + names.firstOrNull { later(it) == "b" } + names.any { later(it) == "z" } + shouted
}
suspend fun uses(name: String, x: Int): String {
    val before = "b$x"
    val got = Resource(name).use { if (x == 1) return later("early $before ${it.name}"); if (x == 2) { val mine = later("mine"); throw IllegalArgumentException(mine) }; later(it.name) + before }
    return got + before
}
suspend fun locks(mutex: Mutex, x: Int): String {
    val owner = Any(); var n = 0L
    for (i in 0..3) {
        val got = mutex.withLock(owner) { n += later(i); if (i == x) return "early $i $n ${mutex.isLocked}"; if (i == 1) continue; "$i$n" }
        println("$got ${mutex.isLocked}")
    }
    return Semaphore(1).withPermit { val all = listOf(1, 2).map { later(it) + n }; later("$all $n") }
}
suspend fun catches(x: Int): String {
    val text = "t$x"
    val result = runCatching { if (x == 1) { val bad = later("bad"); error(bad) }; later(text) }.onFailure { println("failed ${later(it.message)} $text") }.onSuccess { println("good $it ${later(text)}") }
    return result.getOrElse { later("else ${it.message}") } + result.fold({ later(it.length) }, { later(-1) }) + result.map { later(it + it) }.getOrNull() + text
}
suspend fun scopes(text: String?): String {
    val a = text?.let { later(it) + it } ?: run { later("none") }
    val b = StringBuilder(a).apply { append(later("+")); append(length) }.also { println(later(it.toString())) }
    return with(b) { later(length).toString() + this } + buildString { append(later("built")); append(a) } + text?.takeIf { later(it.length) > 1 }
}

fun main() = runBlocking<Unit> {
    val names = listOf("a", "b", "cc")
    println(maps(names)); println(loops(names))
    for (x in 0..2) for (name in listOf("good", "bad")) println(try { uses(name, x) } catch (e: Exception) { "${e.message} ${e.suppressed.map { it.message }}" })
    val mutex = Mutex()
    for (x in listOf(0, 1, 2, 9)) println(locks(mutex, x) + mutex.isLocked)
    for (x in 0..1) println(catches(x))
    println(scopes("text")); println(scopes("t")); println(scopes(null))
    flow { names.forEach { emit(later(it)) }; Resource("flow").use { emit(later(it.name)) } }.map { val y = it + 1; later(y) }.collect { println(it) }
}
