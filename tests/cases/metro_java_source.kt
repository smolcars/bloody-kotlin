// PLUGIN: metro
import app.Action
import app.Binding
import app.Model
import dev.zacsweers.metro.*

@Inject class Screen {
    private val binding: Binding by lazy { Binding() }
    fun show(model: Model = Model("m")) {
        binding.indicator.bind(model)
        println(binding.indicator.onAction { it == Action.Y })
        println(binding.model() == model)
    }
}
@DependencyGraph interface G { val screen: Screen }
fun main() = createGraph<G>().screen.show()
// FILE: app/Indicator.kt
package app
data class Model(val name: String)
enum class Action { X, Y }
class Indicator {
    var last: Model? = null
    fun bind(model: Model) { last = model }
    fun onAction(f: (Action) -> Boolean) = "$last ${Action.entries.map(f)}"
}
// FILE: app/Binding.java
package app;
public final class Binding {
    public final Indicator indicator = new Indicator();
    public Model model() { return indicator.getLast(); }
}
