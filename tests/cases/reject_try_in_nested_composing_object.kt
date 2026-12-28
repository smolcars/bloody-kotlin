// Nor can one be around composable calls in the initializer of a property of a nested object.
// PLUGIN: compose
// REJECT: try catch is not supported around composable function invocations
import androidx.compose.runtime.*
@Composable fun c(k: Int) { println(object { val o = object { val t = try { remember { k } } finally { } } }) }
fun main() {}
