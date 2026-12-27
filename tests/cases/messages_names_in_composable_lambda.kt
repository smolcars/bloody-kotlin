// PLUGIN: compose
// MESSAGES: -Wextra
// The parameters of a lambda that becomes an object with a @Composable function: only written names are judged.
import androidx.compose.runtime.Composable

fun interface Shown { @Composable fun show(a: Pair<Int, Int>, b: Int): String }

val pair = Shown { (a, b), _ -> "$a$b" }
val odd = Shown { `a?`, b -> "$`a?`$b" }
val none = Shown { (_, a: Int), b -> "$a$b" }
