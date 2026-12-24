sealed interface Entry {
    class Custom(val content: (Boolean) -> String) : Entry
    object Empty : Entry
    fun show(enabled: Boolean) = when (this) {
        is Custom -> content(enabled)
        Empty -> ""
    }
    fun other() = when (this) {
        is Custom -> content(3) + content(number()) + content()
        Empty -> ""
    }
}
fun content(n: Int) = n.toString()
fun content() = "!"
fun number() = 4
fun main() {
    check(Entry.Custom { it.toString() }.show(true) == "true")
    check(Entry.Custom { error("unexpected invoke") }.other() == "34!")
}
