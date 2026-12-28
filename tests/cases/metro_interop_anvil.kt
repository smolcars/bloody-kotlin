// PLUGIN: metro
// OPTIONS: -P $METRO:interop-include-anvil-annotations=true -P $METRO:interop-include-dagger-annotations=true -P $METRO:interop-include-javax-annotations=true
// WITH: KC_METRO_INTEROP_CP KC_ANVIL_JAR
// FILE: Main.kt
package app

import com.squareup.anvil.annotations.*
import dagger.*
import dagger.multibindings.StringKey
import javax.inject.Inject
abstract class S private constructor()
abstract class Sub private constructor()
interface Svc { fun s(): String }
interface Other
@ContributesBinding(S::class, boundType = Svc::class) class Impl @Inject constructor() : Svc, Other { override fun s() = "impl" }
@ContributesMultibinding(S::class) @StringKey("k") class InMap @Inject constructor() : Svc { override fun s() = "map" }
@ContributesMultibinding(S::class) class A1 @Inject constructor() : Svc { override fun s() = "a1" }
@ContributesMultibinding(S::class) class A2 @Inject constructor() : Svc { override fun s() = "a2" }
@ContributesMultibinding(S::class, replaces = [A2::class]) class A3 @Inject constructor() : Svc { override fun s() = "a3" }
@ContributesTo(S::class) @Module object Extra { @Provides fun n(): Int = 3 }
@MergeSubcomponent(Sub::class) interface Child { val svc: Svc
@Subcomponent.Factory interface F { fun create(): Child } }
@ContributesTo(S::class) interface Parent { fun child(): Child.F
val n: Int }
@MergeComponent(S::class, exclude = [A1::class]) interface G { val svc: Svc
val set: Set<Svc>
val map: Map<String, Svc> }
fun main() { val g = dev.zacsweers.metro.createGraph<G>(); val p = g as Parent
println("${g.svc.s()} ${g.set.map { it.s() }} ${g.map.mapValues { it.value.s() }} ${p.child().create().svc.s()} ${p.n}") }
