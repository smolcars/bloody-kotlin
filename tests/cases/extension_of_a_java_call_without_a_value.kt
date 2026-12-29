// The `Nothing!` that a function of Java returns fits any type argument, also after an extension.
import java.util.concurrent.CompletableFuture
class Out<out P>(val name: String)
fun <K> locked(g: () -> K): K = g()
fun <R> CompletableFuture<R>.asOut(): Out<R> = Out("out")
fun <R> CompletableFuture<R>.asList(): List<R> = listOf()
fun main() {
    val o: Out<Int> = CompletableFuture.supplyAsync { locked { TODO() } }.asOut()
    val l: List<String> = CompletableFuture.supplyAsync { locked { TODO() } }.asList()
    println(o.name + l)
}
