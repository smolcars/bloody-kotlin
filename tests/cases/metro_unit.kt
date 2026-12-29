// PLUGIN: metro
// LIBRARY: metro
// `Unit?` as the type of a binding and in others.
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

@BindingContainer
object Bindings {
    @Provides fun optional(): Unit? = null
    @Provides fun plain(): Unit = println("plain")
    @Provides fun list(saved: Unit?): List<Unit?> = listOf(saved, Unit)
    @Provides @IntoMap @StringKey("a") fun inMap(): Pair<Unit?, Int> = null to 1
}

@Inject class Holder(val saved: Unit?, val list: List<Unit?>, val later: Provider<Unit?>, val lazy: Lazy<List<Unit?>>)
// FILE: Main.kt
package app

import dev.zacsweers.metro.*
import lib.*

@DependencyGraph(bindingContainers = [Bindings::class])
interface G {
    val saved: Unit?
    val list: List<Unit?>
    val map: Map<String, Pair<Unit?, Int>>
    val holder: Holder
    val later: () -> Unit?
}

@DependencyGraph
interface Given {
    val saved: Unit?

    @DependencyGraph.Factory fun interface Factory { fun create(@Provides saved: Unit?): Given }
}

fun main() {
    val g = createGraph<G>()
    println("${g.saved} ${g.list} ${g.map} ${g.later()} ${g.holder.saved} ${g.holder.list} ${g.holder.later()} ${g.holder.lazy.value}")
    println("${createGraphFactory<Given.Factory>().create(Unit).saved} ${createGraphFactory<Given.Factory>().create(null).saved}")
}
