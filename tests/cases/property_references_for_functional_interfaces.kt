// A reference to a property fits a functional interface, as one to a function does.
import java.util.*
import java.util.concurrent.*
import java.util.function.*
import kotlin.reflect.*
class Ep(val published: Long?, val added: Long, val name: String) { fun size() = name.length }
fun interface Get<T> { fun get(): T }
fun interface Take<A, B> { fun take(a: A): B }
fun one(g: Get<Long>) = "get ${g.get()}"
fun one(g: KProperty0<String>) = "property ${g.name}"
fun two(t: Take<Ep, Long>) = "take"
fun two(t: Comparator<Ep>) = "comparator"
fun three(t: Any) = "any"
fun three(t: Take<Ep, String>) = "take"
fun three(t: KCallable<*>) = "callable"
fun main() {
  val eps = listOf(Ep(3, 1, "b"), Ep(2, 5, "a"), Ep(2, 4, "c"))
  val e = eps[0]
  val c: Comparator<Ep> = Comparator.comparing(Ep::added)
  println(eps.sortedWith(c.thenComparing(Ep::added)).map { it.added })
  println(eps.sortedWith(Comparator.comparing(Ep::added).thenComparing(Ep::name)).map { it.added })
  println(eps.sortedWith(Comparator.comparing(Ep::name).thenComparing(Ep::size).reversed()).map { it.name })
  println(eps.sortedWith(Comparator.comparing<Ep, Long>(Ep::added).thenComparingLong(Ep::added)).map { it.name })
  println(one(e::added)); println(one(e::name)); println(two(Ep::added)); println(three(Ep::name))
  println(Optional.of(eps[0]).map(Ep::name).get()); println(eps.stream().map(Ep::added).toList()); println(eps.stream().mapToLong(Ep::added).sum())
  val pool = Executors.newSingleThreadExecutor(); println(pool.submit(e::name).get()); println(pool.submit(e::size).get()); pool.shutdown()
  println(CompletableFuture.completedFuture(eps[1]).thenApply(Ep::name).get()); println(CompletableFuture.supplyAsync(eps[2]::name).get())
  println(eps.groupBy(Ep::name).keys); println(ConcurrentHashMap<Ep, String>().computeIfAbsent(eps[0], Ep::name))
}
