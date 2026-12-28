// PLUGIN: metro
// OPTIONS: -P $METRO:custom-origin=app/MyOrigin
// WITH: KC_METRO_INTEROP_CP
// FILE: Main.kt
package app

import dev.zacsweers.metro.*
import kotlin.reflect.KClass
annotation class MyOrigin(val value: KClass<*>)
abstract class S private constructor()
interface Svc { fun s(): String }
@ContributesIntoSet(S::class) @Inject class Impl : Svc { override fun s() = "impl" }
@MyOrigin(Impl::class) @ContributesIntoSet(S::class) @Inject class Gen : Svc { override fun s() = "gen" }
@ContributesIntoSet(S::class) @Inject class Other : Svc { override fun s() = "other" }
@DependencyGraph(S::class, excludes = [Impl::class]) interface G { val set: Set<Svc> }
fun main() { println(createGraph<G>().set.map { it.s() }) }
