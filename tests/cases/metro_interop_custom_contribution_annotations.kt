// PLUGIN: metro
// OPTIONS: -P $METRO:custom-contributes-binding=app/MyBinding -P $METRO:custom-contributes-into-set=app/MyIntoSet -P $METRO:custom-contributes-to=app/MyTo
// WITH: KC_METRO_INTEROP_CP
// FILE: Main.kt
package app

import dev.zacsweers.metro.*
import kotlin.reflect.KClass
annotation class MyTo(val scope: KClass<*>)
annotation class MyBinding(val scope: KClass<*>)
annotation class MyIntoSet(val scope: KClass<*>)
abstract class S private constructor()
interface Svc { fun s(): String }
@MyBinding(S::class) class Impl : Svc { override fun s() = "impl" }
@MyIntoSet(S::class) @Inject class InSet : Svc { override fun s() = "set" }
@MyTo(S::class) interface Extra { @Provides fun n(): Int = 3 }
@DependencyGraph(S::class) interface G { val svc: Svc
val set: Set<Svc>
val n: Int }
fun main() { val g = createGraph<G>(); println("${g.svc.s()} ${g.set.map { it.s() }} ${g.n}") }
