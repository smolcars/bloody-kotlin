// PLUGIN: metro
import dev.zacsweers.metro.*

@DependencyGraph interface G { val s: String
@Provides fun s(): String = "s" }

fun main() = println(createGraph<G>().s)
// CASE: gradle defaults
// OPTIONS: -P $METRO:enable-derived-bindings=false -P $METRO:derived-binding-overlap-severity=NONE
// CASE: companion-object
// OPTIONS: -P $METRO:companion-mode=companion-object
// CASE: COMPANION_OBJECT
// OPTIONS: -P $METRO:companion-mode=COMPANION_OBJECT
// CASE: provider getters
// OPTIONS: -P $METRO:force-provider-getters=true
// CASE: overlap severity
// OPTIONS: -P $METRO:derived-binding-overlap-severity=ERROR
// CASE: provider getters off
// OPTIONS: -P $METRO:force-provider-getters=false
