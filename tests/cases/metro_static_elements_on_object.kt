// PLUGIN: metro
// LIBRARY: metro
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

@BindingContainer
@ContributesTo(AppScope::class)
object Module {
    @JvmStatic @Provides @ElementsIntoSet
    fun entries(): Set<String> = setOf("OK")
}
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

@DependencyGraph(AppScope::class) interface G { val entries: Set<String> }
fun main() { println(createGraph<G>().entries.single()) }
