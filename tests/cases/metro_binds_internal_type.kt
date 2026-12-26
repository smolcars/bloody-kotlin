// PLUGIN: metro
// A public class contributed as an internal type: the binding function
// that Metro adds to it isn't checked for exposing the type.
import dev.zacsweers.metro.*

abstract class AppScope private constructor()

internal interface Supervisor { fun s(): String }
interface Controller { fun c(): String }
interface Box<T>

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, binding = binding<Controller>())
@ContributesBinding(AppScope::class, binding = binding<Supervisor>())
@ContributesIntoSet(AppScope::class, binding = binding<Supervisor>())
@ContributesIntoMap(AppScope::class, binding = binding<Supervisor>())
@StringKey("k")
class Service @Inject constructor() : Controller, Supervisor {
    override fun s() = "s"
    override fun c() = "c"
}

@ContributesBinding(AppScope::class)
class Boxed @Inject constructor() : Box<Supervisor>

@DependencyGraph(AppScope::class)
internal interface Graph {
    val supervisor: Supervisor
    val controller: Controller
    val all: Set<Supervisor>
    val byKey: Map<String, Supervisor>
    val box: Box<Supervisor>
}

fun main() {
    val g = createGraph<Graph>()
    println(g.supervisor.s() + g.controller.c() + (g.supervisor === g.controller))
    println("${g.all.map { it.s() }} ${g.byKey.mapValues { it.value.s() }} ${g.box is Boxed}")
}
