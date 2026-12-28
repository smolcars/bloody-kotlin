// PLUGIN: metro
// OPTIONS: -P $METRO:enable-derived-bindings=true
// WITH: KC_METRO_INTEROP_CP
// FILE: Main.kt
package app

import dev.zacsweers.metro.*
interface Svc<T> { fun get(): T }
@ContributesBinding(AppScope::class) @Inject class Real<T>(val t: T) : Svc<T> { override fun get() = t }
@Named("q") @ContributesBinding(AppScope::class) @Inject class Other<T : CharSequence>(val t: T) : Svc<T> { override fun get() = t }
@DependencyGraph(AppScope::class) interface G { val i: Svc<Int>
val s: Svc<String>
@Named("q") val q: Svc<String>
@Provides fun n(): Int = 3
@Provides fun str(): String = "s" }
fun main() { val g = createGraph<G>(); println("${g.i.get()} ${g.s.get()} ${g.q.get()} ${g.q is Other<*>}") }
