// PLUGIN: metro
// LIBRARY: metro
// The graph passes on values of a class that isn't on the class path, and of one whose superclass
// isn't, in a module that also has a Java source that its Kotlin uses and that uses its Kotlin.
import app.Options
import dev.zacsweers.metro.*
import lib.*

@DependencyGraph(AppScope::class, bindingContainers = [Bindings::class]) interface G { val store: Store; val car: Car; val names: Names }
@Inject class Names { val options = Options("first"); override fun toString() = options.text() }
fun main() { val g = createGraph<G>(); println("${g.store} ${g.car} ${g.names}") }
// FILE: app/Options.java
package app;
public final class Options {
    private final Name name;
    public Options(String name) { this.name = new Name(name); }
    public String text() { return "option " + name; }
}
// FILE: app/Name.kt
package app
data class Name(val text: String)
// FILE: lib/Lib.kt
package lib
import dev.zacsweers.metro.*
import hidden.Driver
import hidden.Part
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
