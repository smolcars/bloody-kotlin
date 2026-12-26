// PLUGIN: metro
// LIBRARY: metro
// A library's class can contribute to a scope both as a binding and into a set.
// FILE: lib/Metric.kt
package lib

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding

interface Metric { val name: String }
interface Collector { fun collect(): Int }

@ContributesIntoSet(AppScope::class, binding = binding<Metric>())
@ContributesBinding(AppScope::class, binding = binding<Collector>())
@SingleIn(AppScope::class)
@Inject
class Clicks : Metric, Collector {
    private var count = 0
    override val name get() = "clicks $count"
    override fun collect() = ++count
}

@ContributesBinding(AppScope::class, binding = binding<CharSequence>())
@ContributesIntoSet(AppScope::class, binding = binding<Metric>())
@Inject
class Views : Metric, CharSequence by "views" {
    override val name get() = "views"
}
// FILE: Main.kt
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraph
import lib.*

@SingleIn(AppScope::class)
@DependencyGraph(AppScope::class)
interface AppGraph {
    val metrics: Set<Metric>
    val collector: Collector
    val text: CharSequence
}

fun main() {
    val graph = createGraph<AppGraph>()
    graph.collector.collect()
    println(graph.collector.collect())
    println(graph.metrics.map { it.name }.sorted())
    println(graph.text.length)
}
