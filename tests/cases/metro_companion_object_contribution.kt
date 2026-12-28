// PLUGIN: metro
// LIBRARY: metro
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

interface Thing { fun id(): String }
class Widget {
    @ContributesBinding(AppScope::class)
    companion object Factory : Thing {
        override fun id() = "OK"
    }
}
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

@DependencyGraph(AppScope::class) interface G { val thing: Thing }
fun main() { println(createGraph<G>().thing.id()) }
