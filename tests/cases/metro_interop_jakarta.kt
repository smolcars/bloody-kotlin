// PLUGIN: metro
// OPTIONS: -P $METRO:interop-include-jakarta-annotations=true
// WITH: KC_METRO_INTEROP_CP
// PRINTS: 3 true
// FILE: Main.kt
package app

import dev.zacsweers.metro.*
import jakarta.inject.Inject
import jakarta.inject.Named
import jakarta.inject.Provider
import jakarta.inject.Singleton
@Singleton class Db @Inject constructor()
class Repo @Inject constructor(val db: Provider<Db>, @Named("n") val n: Int)
@Singleton @DependencyGraph interface G { val repo: Repo
@Provides @Named("n") fun n(): Int = 3 }
fun main() { val r = createGraph<G>().repo; println("${r.n} ${r.db.get() === r.db.get()}") }
