// PLUGIN: metro
// LIBRARY: metro
// FILE: hidden/Engine.kt
package engine
interface Marker
class Engine(val size: Int)
class Handle(val id: Int)
// FILE: lib/Session.kt
package feature
import engine.*
import dev.zacsweers.metro.*
abstract class SessionScope private constructor()
interface PublicApi { fun size(): Int }
@Inject @ContributesBinding(SessionScope::class, binding = binding<PublicApi>())
class Controller(private val engine: Engine) : Marker, PublicApi {
    override fun size() = engine.size
}
@BindingContainer @ContributesTo(SessionScope::class)
object Bindings {
    @Provides fun engine(id: Int): Engine = Engine(id)
}
@GraphExtension(SessionScope::class)
interface Session {
    val api: PublicApi
    val jobFactory: Job.Factory
    @ContributesTo(AppScope::class) @GraphExtension.Factory
    interface Builder { fun make(@Provides id: Int): Session }
}

@AssistedInject class Job(@Assisted private val handle: Handle) {
    fun id() = handle.id
    @AssistedFactory interface Factory {
        fun create(handle: Handle): Job
    }
}
fun extra(session: Session) = session.jobFactory.create(Handle(9)).id()
// FILE: Main.kt
// CASE: graph
import feature.*
import dev.zacsweers.metro.*
@DependencyGraph(AppScope::class) interface Root
fun main() {
    val factory = createGraph<Root>() as Session.Builder
    val session = factory.make(5)
    check(session.api.size() == 5)
    check(extra(session) == 9)
}
// CASE: use
// REJECT: cannot access 'engine.Marker'
import feature.*
import dev.zacsweers.metro.*
@DependencyGraph(AppScope::class) interface AnotherRoot
fun value(input: Controller) = input.size()
