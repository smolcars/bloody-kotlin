// PLUGIN: metro
// LIBRARY: metro
// A graph passes on values of a library's internal types, and of types whose
// superclass isn't on its class path.
// FILE: lib/Lib.kt
package lib

import dev.zacsweers.metro.*
import hidden.Fragment

internal interface Supervisor { fun s(): String }
interface Controller { fun c(): String }

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, binding = binding<Controller>())
@ContributesBinding(AppScope::class, binding = binding<Supervisor>())
@Inject
class Impl : Controller, Supervisor {
    var calls = 0
    override fun s() = "s${++calls}"
    override fun c() = "c${++calls}"
}

class Service {
    @Inject internal lateinit var supervisor: Supervisor
    @Inject internal lateinit var provider: Provider<Supervisor>
    @Inject internal var named: String = ""
    fun show() = supervisor.s() + provider().s() + named
}

@HasMemberInjections
open class Viewer : Fragment() {
    @Inject lateinit var name: String
}

interface Injects {
    fun inject(service: Service)
    fun inject(viewer: Viewer)
}

object Views {
    fun check(injects: Injects) {
        val v = Viewer()
        injects.inject(v)
        println(v.base + v.name)
    }
}
// FILE: lib/Hidden.kt
package hidden

open class Fragment { val base = "base" }
// FILE: Main.kt
import dev.zacsweers.metro.*
import lib.*

@DependencyGraph(AppScope::class)
interface AppGraph : Injects {
    val c: Controller
    @Provides fun name(): String = "name"
}

fun main() {
    val g = createGraph<AppGraph>()
    val s = Service()
    g.inject(s)
    println(s.show() + g.c.c())
    Views.check(g)
}
