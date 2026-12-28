// A local class is no part of the composable that it is in, unlike an object expression's initializers.
// PLUGIN: compose
// REJECT: @Composable invocations can only happen from the context of a @Composable function
import androidx.compose.runtime.*
@Composable fun four(k: Int) { class Local { val s = remember { k } }; Local() }
fun main() {}
