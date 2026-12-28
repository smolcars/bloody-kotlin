// PLUGIN: metro
// LIBRARY: factories
// FILE: lib/lib.kt
package lib7
import dev.zacsweers.metro.*
@Inject class Dep(val s: String)
@Inject class Gen<T>(val t: T, val p: Provider<String>, val l: Lazy<Int>, val f: () -> Long)
@Inject class Mem(val d: Dep) { @Inject lateinit var x: String; var n = 0; @Inject fun setY(@Named("y") y: Int) { n = y } }
class OnlyMem { @Inject lateinit var x: String }
@HasMemberInjections open class Base { @Inject lateinit var bx: String }
@Inject class Derived : Base()
@Inject class WithDef(val s: String, @Named("n") val n: Int = s.length + 1)
@Inject class PL(val p: Provider<Lazy<String>>)
interface Svc
@ContributesBinding(AppScope::class) @Inject class SvcImpl : Svc
@BindingContainer object Mod { @Provides fun l(s: String): Long = s.length.toLong()
  @Provides @Named("q") val q: String get() = "q"
  @Provides @IntoSet fun one(): Int = 1 }
@BindingContainer class CMod(val base: Int) { @Provides fun b(@Named("e") e: Int = 5): Byte = (e + base).toByte()
  @Provides fun ch(p: Provider<Byte>): Char = 'a' + p().toInt() }
@ContributesTo(AppScope::class) interface Contributed { @Provides fun d(): Double = 1.5 }
@BindingContainer interface IMod { companion object { @Provides fun f(): Float = 2f } }
// FILE: Main.kt
package app
import dev.zacsweers.metro.*
import lib7.*
@DependencyGraph(AppScope::class, bindingContainers = [Mod::class, IMod::class]) interface G {
  val dep: Dep
  val gen: Gen<String>
  val mem: Mem
  val only: MembersInjector<OnlyMem>
  val derived: Derived
  val wd: WithDef
  val pl: PL
  val svc: Svc
  val l: Long
  @Named("q") val q: String
  val set: Set<Int>
  val b: Byte
  val ch: Char
  val d: Double
  val f: Float
  @Provides fun s(): String = "s"
  @Provides fun i(): Int = 7
  @Provides @Named("y") fun y(): Int = 3
  @DependencyGraph.Factory interface F { fun create(@Includes c: CMod): G }
}
fun main() {
  val g = createGraphFactory<G.F>().create(CMod(4))
  println("${g.dep.s} ${g.gen.t} ${g.gen.p()} ${g.gen.l.value} ${g.gen.f()} ${g.mem.d.s} ${g.mem.x} ${g.mem.n}")
  val o = OnlyMem(); g.only.injectMembers(o)
  println("${o.x} ${g.derived.bx} ${g.wd.n} ${g.pl.p().value} ${g.svc is SvcImpl} ${g.l} ${g.q} ${g.set}")
  println("${g.b} ${g.ch} ${g.d} ${g.f}")
}
