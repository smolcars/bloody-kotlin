import androidx.compose.runtime.Composable
// 🦉
fun plain(): Int = 1
@Composable private fun Body() { plain() }
@Composable fun Count(n: Int): Int = n
interface Group {
    @Composable fun Local() = Body()
    val state: Int @Composable get() = 99
}
