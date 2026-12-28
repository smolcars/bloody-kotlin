// PLUGIN: metro
// REJECT: Impl
// A star import doesn't bring in the object that Metro writes into the factory.
// FILE: app/Graph.kt
package app

import dev.zacsweers.metro.*

@DependencyGraph interface Graph {
    @DependencyGraph.Factory abstract class Maker { abstract fun create(): Graph }
}
// FILE: Main.kt
import app.Graph.Maker.*

class Impl

val value: Any = Impl

fun main() {}
