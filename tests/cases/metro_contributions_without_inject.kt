// PLUGIN: metro
// A class that contributes itself needs no @Inject. An object and an assisted factory can contribute too.
import dev.zacsweers.metro.*

interface Service { val name: String }

@ContributesIntoSet(AppScope::class)
class Plain : Service { override val name get() = "plain" }

@ContributesIntoSet(AppScope::class)
open class Open : Service { override val name get() = "open" }

@ContributesIntoSet(AppScope::class)
object Single : Service { override val name get() = "object" }

@ContributesIntoSet(AppScope::class)
class Second(val size: Int) : Service {
    @Inject constructor() : this(2)
    override val name get() = "second $size"
}

interface Maker { fun create(size: Int): Made }

@AssistedInject
class Made(@Assisted val size: Int)

@ContributesBinding(AppScope::class)
@AssistedFactory
interface MadeFactory : Maker { override fun create(size: Int): Made }

@DependencyGraph(AppScope::class)
interface Graph {
    val services: Set<Service>
    val maker: Maker
}

fun main() {
    val graph = createGraph<Graph>()
    println(graph.services.map { it.name }.sorted())
    println(graph.maker.create(3).size)
}
