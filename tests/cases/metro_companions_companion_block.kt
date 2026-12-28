// PLUGIN: metro
// LIBRARY OPTIONS: -Xcompanion-blocks -P $METRO:companion-mode=companion-block -P $METRO:generate-classes-in-ir=true
// OPTIONS: -Xcompanion-blocks -P $METRO:companion-mode=companion-block -P $METRO:generate-classes-in-ir=true
// LIBRARY: metro
// FILE: lib/lib.kt
package lib

import dev.zacsweers.metro.*

@DependencyGraph interface Empty {
companion { @Provides val providedText: String get() = "empty" }
val text: String
companion object { val marker = "user" }
}
@DependencyGraph interface Sam { val text: String
@DependencyGraph.Factory fun interface Factory { fun build(@Provides text: String): Sam } }
@DependencyGraph interface Abstract { val n: Int
@DependencyGraph.Factory abstract class Factory { abstract fun create(@Provides n: Int): Abstract } }
@DependencyGraph interface Defaults { @Named("t") val text: String
val suffix: String
@DependencyGraph.Factory interface Factory {
fun build(@Provides @Named("t") text: String = defaultText(), @Provides suffix: String = text + "-s"): Defaults
fun defaultText(): String = "d"
} }
// FILE: Main.kt
package app

import dev.zacsweers.metro.*

import lib.*

@DependencyGraph interface Own { val n: Long
companion { @Provides fun n(): Long = 9 } }
@DependencyGraph interface Single { val text: String
@Provides fun t(): String = "single"
companion object : Single by createGraph() }
fun main() {
val ref: (String) -> Sam = Sam::build
println("${createGraph<Empty>().text} ${Empty().text} ${Empty.marker} ${createGraphFactory<Sam.Factory>().build("f").text} ${Sam.build("s").text} ${ref("r").text}")
println("${createGraphFactory<Abstract.Factory>().create(1).n} ${Abstract.factory().create(2).n} ${Defaults.build().suffix} ${Defaults.build("c").suffix}")
println("${Own().n} ${createGraph<Own>().n} ${Single.text} ${Single().text}")
}
