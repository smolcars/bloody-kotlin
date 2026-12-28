// PLUGIN: metro
// MESSAGES:
// The plugin's classes are written for the declarations here. Errors in the code around them keep their own positions.
import dev.zacsweers.metro.*

val plain = "not a constant"

@Suppress(plain) fun before() = 1

@Inject class Engine(val size: Int) {
    @Suppress(plain) fun start() = size
}

@Inject class Car(
    val engine: Engine,
    @Suppress(plain) val name: String,
) {
    val described get() = name; @Suppress(plain) val again get() = name
}

@DependencyGraph(AppScope::class) interface Graph {
    val car: Car
    @Provides fun size(text: CharSequence): Int = text.length
    @Provides fun name(size: Int): String {
        @Suppress(plain) val inside = size
        return "$inside"
    }
    @DependencyGraph.Factory fun interface Factory { @Suppress(plain) fun create(@Provides text: CharSequence): Graph }
}

fun use() {
    val graph = createGraphFactory<Graph.Factory>().create("text")
    @Suppress(plain) println(graph.car.name)
}

@Suppress(plain) fun after() = 1
