// PLUGIN: metro
// OPTIONS: -Xcompanion-blocks -P plugin:dev.zacsweers.metro.compiler:companion-mode=companion-block -P plugin:dev.zacsweers.metro.compiler:generate-classes-in-ir=true
// The factories of two graphs inherit a function with a default value from an interface in the file of one of them.
// FILE: Other.kt
import dev.zacsweers.metro.*

@DependencyGraph interface Other {
    val count: Int
    @DependencyGraph.Factory interface Factory : Maker<Other>
}
// FILE: Main.kt
import dev.zacsweers.metro.*

interface Maker<T> { fun make(@Provides count: Int = 1): T }

@DependencyGraph interface Own {
    val count: Int
    @DependencyGraph.Factory interface Factory : Maker<Own>
}

fun creators(graph: Class<*>) = graph.declaredMethods.map { it.name }.filter { it.startsWith("make") }.sorted()

fun main() {
    println(createGraphFactory<Own.Factory>().make().count)
    println(createGraphFactory<Other.Factory>().make(2).count)
    println(creators(Own::class.java))
    println(creators(Other::class.java))
}
