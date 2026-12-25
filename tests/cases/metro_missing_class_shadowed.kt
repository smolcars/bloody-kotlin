// PLUGIN: metro
// LIBRARY: metro
// As metro_missing_class, in a module with a class of the name of one on the class path.
import dev.zacsweers.metro.*
import lib.*

@DependencyGraph(AppScope::class, bindingContainers = [Bindings::class]) interface G { val store: Store; val car: Car }
fun main() { val g = createGraph<G>(); println("${g.store} ${g.car}") }
// FILE: Shadow.kt
package lib
class ShadowMe
// FILE: lib/Lib.kt
package lib
import dev.zacsweers.metro.*
import hidden.Driver
import hidden.Part
class ShadowMe
@Inject @SingleIn(AppScope::class) @ContributesBinding(AppScope::class) class Engine : Part { override val name = "engine" }
@Inject class Car(val part: Part) { override fun toString() = "car with ${part.name}" }
class Store(val driver: Driver, val lazy: Lazy<Driver>) { override fun toString() = "store of $driver ${lazy.value === driver}" }
@BindingContainer object Bindings {
    @Provides @SingleIn(AppScope::class) fun driver(): Driver = Driver("driver")
    @Provides fun store(driver: Driver, lazy: Lazy<Driver>): Store = Store(driver, lazy)
}
// FILE: lib/Driver.kt
package hidden
data class Driver(val name: String)
interface Part { val name: String }
