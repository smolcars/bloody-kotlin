// A try can't be around composable calls in an object expression's initializers either.
// PLUGIN: compose
// REJECT: try catch is not supported around composable function invocations
import androidx.compose.runtime.*
@Composable fun c(k: Int) { println(object { init { try { println(remember { k }) } finally { } } }) }
fun main() {}
