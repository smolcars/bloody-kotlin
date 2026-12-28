// PLUGIN: metro
// OPTIONS: -P $METRO:enable-derived-bindings=true
// WITH: KC_METRO_INTEROP_CP
// FILE: Main.kt
package app

import dev.zacsweers.metro.*
interface Repo<T> { fun get(): T }
class RepoImpl<T>(val t: T) : Repo<T> { override fun get() = t }
class Box<T>(val v: T)
@SingleIn(AppScope::class) class Counter<T>(val t: T)
class Wrap<T> @Inject constructor(val t: T) { var tag = "inject" }
@GraphExtension interface Ext { val b: Box<Long> }
@SingleIn(AppScope::class) @DependencyGraph(AppScope::class) interface G {
val r: Repo<String>
val bs: Box<String>
val bi: Box<Int>
val bb: Box<Box<Int>>
val c1: Counter<String>
val c2: Counter<String>
val w: Wrap<Int>
val ext: Ext
@Provides fun s(): String = "s"
@Provides fun i(): Int = 3
@Provides fun l(): Long = 7L
@Provides fun <T> repoImpl(t: T): RepoImpl<T> = RepoImpl(t)
@Binds fun <T> bind(impl: RepoImpl<T>): Repo<T>
@Provides fun <T> box(t: T): Box<T> = Box(t)
@Provides fun boxInt(): Box<Int> = Box(42)
@Provides fun <T> bbox(b: Box<T>): Box<Box<T>> = Box(Box(b.v))
@SingleIn(AppScope::class) @Provides fun <T> counter(t: T): Counter<T> = Counter(t)
@Provides fun <T : Any> wrap(t: T): Wrap<T> = Wrap(t).also { it.tag = "derived" } }
fun main() { val g = createGraph<G>(); println("${g.r.get()} ${g.bs.v} ${g.bi.v} ${g.bb.v.v} ${g.c1 === g.c2} ${g.w.tag} ${g.ext.b.v}") }
