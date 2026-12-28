// PLUGIN: metro
// PRINTS: 0 1 2 true true
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

class Unused
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

@Inject class S {
@Inject lateinit var self: Lazy<S>
val n = count++
companion object { var count = 0 }
}
@SingleIn(AppScope::class) @Inject class T {
@Inject lateinit var self: Provider<T>
lateinit var lz: Lazy<T>
@Inject fun take(f: Lazy<T>) { lz = f }
}
@DependencyGraph(AppScope::class) interface G { val s: S
val t: T }
fun main() {
val g = createGraph<G>()
val s = g.s
val t = g.t
println("${s.n} ${s.self.value.n} ${s.self.value.self.value.n} ${t.self() === t} ${t.lz.value === t}")
}
