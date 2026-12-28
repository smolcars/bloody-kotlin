// A try can't be around composable calls, nor around an object expression whose initializers have some.
// PLUGIN: compose
// REJECT: try catch is not supported around composable function invocations
import androidx.compose.runtime.*
@Composable fun a(k: Int) { try { println(object { val x = remember { k } }) } finally { println(1) } }
fun main() {}
