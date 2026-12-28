// REJECT: ambig
// The library's property can be read as well.
interface InContext { context(_: String) val value: Int }
fun <T> read(t: T): Int where T : InContext, T : Lazy<Int> = with("") { t.value }
fun main() {}
