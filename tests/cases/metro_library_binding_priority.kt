// PLUGIN: metro
// LIBRARY: metro
// Of a library's bindings of one type, the one with the highest priority wins.
// FILE: lib/Stacks.kt
package lib

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

interface Stack { val name: String }

@ContributesBinding(AppScope::class)
@Inject
class Plain : Stack { override val name get() = "plain" }

@ContributesBinding(scope = AppScope::class, priority = Int.MAX_VALUE)
@Inject
class Better : Stack { override val name get() = "better" }
// FILE: Main.kt
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.createGraph
import lib.Stack

@DependencyGraph(AppScope::class)
interface AppGraph { val stack: Stack }

fun main() = println(createGraph<AppGraph>().stack.name)
