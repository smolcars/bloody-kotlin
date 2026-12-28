// PLUGIN: metro
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

@DependencyGraph interface LibGraph {
val tag: String
@DependencyGraph.Factory abstract class Factory { abstract fun create(@Provides tag: String): LibGraph }
}
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

fun main() { println(createGraphFactory<LibGraph.Factory>().create("t").tag) }
