// An explicit backing field's initializer isn't part of the code around the object.
// PLUGIN: compose
// REJECT: @Composable invocations can only happen from the context of a @Composable function
import androidx.compose.runtime.*
@Composable fun a(k: Int): Any = object {
    val s: Any
        field = remember { "$k" }
}
fun main() { }
