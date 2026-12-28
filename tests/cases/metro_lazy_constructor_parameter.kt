// PLUGIN: metro
// LIBRARY: metro
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

@Inject class Engine { fun power() = 7 }
@Inject class Car(private val engine: Lazy<Engine>) { fun describe() = "car " + engine.value.power() }
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

@DependencyGraph interface G { val car: Car }
fun main() { println(createGraph<G>().car.describe()) }
