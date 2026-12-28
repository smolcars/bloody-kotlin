// PLUGIN: metro
// OPTIONS: -P $METRO:interop-include-javax-annotations=true
// WITH: KC_METRO_INTEROP_CP
// PRINTS: http://x true true
// PRINTS: http://x
// FILE: Main.kt
package app

import dev.zacsweers.metro.*
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
@Singleton class Db @Inject constructor()
class Repo @Inject constructor(val db: Db, @Named("url") val url: String, val p: javax.inject.Provider<Db>)
class Mem { @Inject lateinit var repo: Repo }
@Singleton @DependencyGraph interface G { val repo: Repo
val db: javax.inject.Provider<Db>
fun inject(m: Mem)
@Provides @Named("url") fun url(): String = "http://x" }
fun main() { val g = createGraph<G>(); val r = g.repo; println("${r.url} ${r.db === g.db.get()} ${r.p.get() === r.db}"); val m = Mem(); g.inject(m); println(m.repo.url) }
