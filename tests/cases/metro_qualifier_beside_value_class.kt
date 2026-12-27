// PLUGIN: metro
// LIBRARY: metro
// A constructor that takes a value class has its annotations on the hidden
// constructor beside it, also those of its other parameters.
// FILE: lib/Clients.kt
package lib

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named

@JvmInline
value class Dsn(val value: String)

interface Client { val name: String }

@ContributesBinding(AppScope::class)
@Inject
class RealClient(@Named("app") private val context: String, private val dsn: Dsn?) : Client {
    override val name get() = "$context $dsn"
}

class Second @Inject constructor(private val dsn: Dsn?, @Named("app") private val context: String) {
    val name get() = "$dsn $context"
}

@AssistedInject
class Third(@Named("app") private val context: String, @Assisted val dsn: Dsn) {
    @AssistedFactory
    interface Factory { fun create(dsn: Dsn): Third }

    val name get() = "$context $dsn"
}
// FILE: Main.kt
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraphFactory
import lib.Client
import lib.Dsn
import lib.Second
import lib.Third

@DependencyGraph(AppScope::class)
interface AppGraph {
    val client: Client
    val second: Second
    val third: Third.Factory

    @Provides fun dsn(): Dsn? = Dsn("dsn")

    @DependencyGraph.Factory
    interface Factory { fun create(@Named("app") @Provides context: String): AppGraph }
}

fun main() {
    val graph = createGraphFactory<AppGraph.Factory>().create("context")
    println(graph.client.name)
    println(graph.second.name)
    println(graph.third.create(Dsn("own")).name)
}
