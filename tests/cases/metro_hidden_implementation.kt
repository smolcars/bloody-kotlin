// PLUGIN: metro
// LIBRARY: metro
// FILE: lib/Backend.kt
package hidden
class Backend(val id: Int)
// FILE: lib/Store.kt
package store
import hidden.Backend
import dev.zacsweers.metro.*
@ContributesTo(AppScope::class)
interface Store {
    @Provides @SingleIn(AppScope::class) fun backend(): Backend = Backend(6)
    @Provides fun size(backend: Backend): Int = backend.id
}
// FILE: Main.kt
// CASE: graph
import dev.zacsweers.metro.*
@DependencyGraph(AppScope::class) interface StoreGraph { val size: Int }
fun main() { check(createGraph<StoreGraph>().size == 6) }
// CASE: use
// REJECT: cannot access class 'hidden.Backend'
import store.Store
fun consume(store: Store) = store.backend()
