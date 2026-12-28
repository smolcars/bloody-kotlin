// PLUGIN: metro
// LIBRARY: metro
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

abstract class UserScope private constructor()
@GraphExtension(UserScope::class) interface Session {
    val id: String
    @ContributesTo(AppScope::class)
    @GraphExtension.Factory interface Builder {
        fun make(@Provides id: String): Session
    }
}
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

@DependencyGraph(AppScope::class) interface G
fun main() { println((createGraph<G>() as Session.Builder).make("OK").id) }
