import androidx.compose.runtime.Composable

// The code of these lambdas and objects is copied into Use.kt, which has fewer lines.



























inline fun makeContent(): @Composable () -> Unit = { }
/*é*/ inline fun makeOther(): @Composable () -> Unit = { }
/*é😀*/ @Composable fun named() { }
interface Screen { @Composable fun Content() }
inline fun screen(crossinline body: @Composable () -> Unit): Screen =
    object : Screen { @Composable override fun Content() { body() } }
