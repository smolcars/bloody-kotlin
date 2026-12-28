// A getter of an object expression runs later.
// PLUGIN: compose
// REJECT: @Composable invocations can only happen from the context of a @Composable function
import androidx.compose.runtime.*
@Composable fun eight(k: Int) { println(object { val s: Int get() = remember { k } }) }
fun main() {}
