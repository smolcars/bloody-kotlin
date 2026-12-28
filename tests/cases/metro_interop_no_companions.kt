// PLUGIN: metro
// OPTIONS: -P $METRO:companion-mode=none
// WITH: KC_METRO_INTEROP_CP
// FILE: Main.kt
package app

import dev.zacsweers.metro.*
@DependencyGraph interface H { val n: Int
@DependencyGraph.Factory interface F { fun create(@Provides n: Int): H } }
@DependencyGraph interface A { val n: Int
@DependencyGraph.Factory abstract class F { abstract fun create(@Provides n: Int): A } }
@DependencyGraph interface G { val s: String
@Provides fun s(): String = "g"
companion object { val x = 1 } }
fun use(f: H.F) = f.create(9).n
fun main() { println("${createGraph<G>().s} ${createGraphFactory<H.F>().create(4).n} ${use(createGraphFactory())} ${createGraphFactory<A.F>().create(5).n} " +
"${H::class.java.declaredClasses.map { it.simpleName }.sorted()} ${G.Companion::class.java.declaredMethods.map { it.name }} ${H.F::class.java.declaredClasses.map { it.simpleName }}") }
