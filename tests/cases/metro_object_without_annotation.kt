// PLUGIN: metro
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

object Plain
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

@DependencyGraph interface G { val thing: Plain }
fun main() { println(createGraph<G>().thing === Plain) }
