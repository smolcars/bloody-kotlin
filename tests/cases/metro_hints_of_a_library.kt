// PLUGIN: metro
// LIBRARY: metro
// CASE: default package
// FILE: lib/Real.kt
import dev.zacsweers.metro.*

interface I
@ContributesBinding(AppScope::class) @Inject class Real : I
// FILE: Main.kt
import dev.zacsweers.metro.*

@DependencyGraph(AppScope::class) interface G { val i: I }

fun main() = println(createGraph<G>().i::class.java)
// CASE: internal class
// REJECT: class Real is not public
// FILE: lib/Real.kt
package a

import dev.zacsweers.metro.*

interface I
@ContributesBinding(AppScope::class) @Inject internal class Real : I
// FILE: Main.kt
import dev.zacsweers.metro.*
import a.I

@DependencyGraph(AppScope::class) interface G { val i: I }

fun main() = println(createGraph<G>().i::class.java)
