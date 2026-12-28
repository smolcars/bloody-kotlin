// PLUGIN: metro
// PRINTS: t 3 t
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

@HasMemberInjections abstract class View { @Inject lateinit var title: String
var width = 0
@Inject fun measure(@Named("w") w: Int) { width = w } }
class Screen : View() { @Inject lateinit var sub: Lazy<String> }
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

@DependencyGraph interface G { val screens: MembersInjector<Screen>
@Provides fun t(): String = "t"
@Provides @Named("w") fun w(): Int = 3 }
fun main() { val s = Screen(); createGraph<G>().screens.injectMembers(s); println("${s.title} ${s.width} ${s.sub.value}") }
