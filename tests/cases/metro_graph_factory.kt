// PLUGIN: metro
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

@Inject class Service { fun name() = "service" }
@DependencyGraph interface LibGraph {
val service: Service
val tag: String
@DependencyGraph.Factory interface Factory { fun create(@Provides tag: String): LibGraph }
}
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

fun main() {
val g = createGraphFactory<LibGraph.Factory>().create("t")
println(g.service.name() + " " + g.tag)
}
