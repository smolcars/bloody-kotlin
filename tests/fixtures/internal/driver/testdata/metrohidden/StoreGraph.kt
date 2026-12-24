import dev.zacsweers.metro.*
@DependencyGraph(AppScope::class) interface StoreGraph { val size: Int }
fun main() { check(createGraph<StoreGraph>().size == 6) }
