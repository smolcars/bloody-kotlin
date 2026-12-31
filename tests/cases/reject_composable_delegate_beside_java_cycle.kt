// The search for the interface's annotations goes through the class's other supertypes, and one of Java can extend itself.
// PLUGIN: compose
// REJECT: unresolved reference
import androidx.compose.runtime.*
interface I { @NonRestartableComposable @Composable fun Show(); @get:NonRestartableComposable @get:Composable val got: Unit }
class By(x: I) : J, I by x { fun bad() = missing() }
fun main() {}
// FILE: J.java
public interface J extends J {}
