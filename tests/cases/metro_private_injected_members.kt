// PLUGIN: metro
// LIBRARY: metro
// FILE: lib/InjectLib.kt
package fixtures
import dev.zacsweers.metro.*
@Inject class Engine { fun value() = 42 }
@HasMemberInjections abstract class Base {
    @Inject private lateinit var engine: Engine
    @Inject @Named("b") private lateinit var url: String
    @Inject protected lateinit var status: Engine
    fun ready() = ::status.isInitialized
    fun endpoint() = url
    fun run() = engine.value()
}
class Widget : Base()
// FILE: Main.kt
// CASE: injected
import dev.zacsweers.metro.*
import fixtures.*
@DependencyGraph interface Root {
    fun inject(w: Widget)
    @Provides fun fallback(): String = "default"
    @Provides @Named("b") fun selected(): String = "selected"
}
fun main() {
    val w = Widget()
    check(!w.ready())
    createGraph<Root>().inject(w)
    check(w.ready())
    check(w.run() == 42)
    check(w.endpoint() == "selected") { w.endpoint() }
}
// CASE: used
// REJECT: cannot access 'engine': it is private in 'Base'
import fixtures.*
fun bypass(w: Widget, value: Engine) {
    w.engine = value
}
