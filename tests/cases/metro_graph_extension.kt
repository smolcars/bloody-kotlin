// PLUGIN: metro
// LIBRARY: metro
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

abstract class UserScope private constructor()
@Inject @SingleIn(UserScope::class) class Session { val id = "session" }
@GraphExtension(UserScope::class) interface UserGraph {
val session: Session
@ContributesTo(AppScope::class) @GraphExtension.Factory interface Factory { fun createUser(): UserGraph }
}
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

@DependencyGraph(AppScope::class) interface G
fun main() {
val u = (createGraph<G>() as UserGraph.Factory).createUser()
println(u.session.id + " " + (u.session === u.session))
}
