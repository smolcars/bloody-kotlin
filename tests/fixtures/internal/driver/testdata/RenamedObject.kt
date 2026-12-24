package nested
import nested.Archive.valid as isValid
object Archive {
    fun valid(value: Int) = value > 1
}
sealed interface Format {
    data class Archive(val value: Int) : Format
    companion object {
        fun select(x: Int) = if (isValid(x)) Archive(x) else null
    }
}
fun main() {
    check(Format.select(1) == null)
    check(Format.select(2) == Format.Archive(2))
}
