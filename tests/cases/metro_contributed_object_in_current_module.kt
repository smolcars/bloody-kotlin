// PLUGIN: metro
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

interface Name { fun id(): String }
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

@ContributesBinding(AppScope::class) object One : Name { override fun id() = "OK" }
@DependencyGraph(AppScope::class) interface G { val name: Name }
fun main() { println(createGraph<G>().name.id()) }
