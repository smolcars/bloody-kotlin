// The arguments of the superclass's constructor can't call composables.
// PLUGIN: compose
// REJECT: @Composable invocations can only happen from the context of a @Composable function
import androidx.compose.runtime.*
open class Base(val b: Int)
@Composable fun three() { println(object : Base(remember { 3 }) { }) }
fun main() {}
