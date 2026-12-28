// PLUGIN: metro
// The name of the class that implements a graph is also that of other classes.
// FILE: Main.kt
import dev.zacsweers.metro.*

interface I { val text: String }

@Inject class Impl : I { override val text get() = "the class" }

@DependencyGraph interface G {
    val i: I
    val impl: Impl
    @Binds fun Impl.bind(): I
}

@Inject class Factory(val i: I)

@DependencyGraph interface WithFactory {
    val factory: Factory
    @Provides fun i(count: Int): I = object : I { override val text get() = "number $count" }
    @DependencyGraph.Factory interface Maker { fun create(@Provides count: Int): WithFactory }
}

fun main() {
    println(createGraph<G>().i.text)
    println(createGraph<G>().impl.text)
    println(createGraphFactory<WithFactory.Maker>().create(3).factory.i.text)
    println(other.text(impls.Impl()))
}
// FILE: impls/Impl.kt
package impls

class Impl { val text get() = "imported" }
// FILE: app/Graph.kt
package app

import dev.zacsweers.metro.*

@DependencyGraph interface Graph { class Nested }
// FILE: other/Use.kt
package other

import app.Graph.*
import impls.*

fun text(x: Impl): String = x.text + Nested().toString().isNotEmpty()
