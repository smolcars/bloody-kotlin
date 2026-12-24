import feature.*
import dev.zacsweers.metro.*
@DependencyGraph(AppScope::class) interface AnotherRoot
fun value(input: Controller) = input.size() // ERROR cannot access 'engine.Marker'
