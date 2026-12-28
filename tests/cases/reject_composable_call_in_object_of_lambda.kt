// The object's initializers run in the lambda, which isn't composable.
// PLUGIN: compose
// REJECT: @Composable invocations can only happen from the context of a @Composable function
import androidx.compose.runtime.*
@Composable fun five(k: Int) { val l = { object { val s = remember { k } } }; l() }
fun main() {}
