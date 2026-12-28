// PLUGIN: metro
// OPTIONS: -P $METRO:custom-optional-binding=app/MyOptional
// WITH: KC_METRO_INTEROP_CP
// FILE: Main.kt
package app

import dev.zacsweers.metro.*
annotation class MyOptional
@DependencyGraph interface G {
@MyOptional val s: String get() = "none"
@MyOptional val n: Long get() = 0L
@Provides fun str(): String = "q" }
fun main() { val g = createGraph<G>(); println("${g.s} ${g.n}") }
