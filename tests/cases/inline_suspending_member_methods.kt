import java.lang.reflect.Modifier
import kotlin.coroutines.*

interface S { suspend fun go(n: Int): Int }

// kotlinc writes one method for inliners for each inline member of the object, or the JVM can't load the class.
inline fun member(crossinline b: suspend (Int) -> Int): S = object : S {
    suspend inline fun open(c: (Int) -> Int): Int { val a = b(1); return c(a) + b(2) }
    suspend inline fun tail(c: (Int) -> Int): Int = b(c(3))
    private suspend inline fun hidden(c: (Int) -> Int): Int { val a = b(4); return c(a) + b(5) }
    suspend fun plain(n: Int): Int { val a = b(n); return a + b(6) }
    override suspend fun go(n: Int): Int = open { it * n } + tail { it + n } + hidden { it - n } + plain(n)
}

fun main() {
    val block: suspend () -> Int = { member { it * 10 }.go(3) }
    block.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrThrow()) })
    val made = Class.forName("MainKt\$member\$1")
    made.declaredMethods.filter { it.name.substringBefore('$') in setOf("open", "tail", "hidden") }.map { "${Modifier.toString(it.modifiers)} ${it.name} ${it.parameterCount}" }.sorted().forEach(::println)
}
