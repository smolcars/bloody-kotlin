import wiring.Setting
import java.io.File

fun main() {
    val result = Setting(File("base", "child").apply { check(name.isNotEmpty()) })
    check(result.key == "child")
}
