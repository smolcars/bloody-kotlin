sealed interface Entry
class Open : Entry
class Closed : Entry
class Ignore : Entry
private fun Entry.total(): Int {
    val a = when (this) {
        is Open -> 1
        is Closed -> 2
        is Ignore -> return 0
    }
    val b = when(this) {
        is Open -> 10
        is Closed -> 20
    }
    return a + b
}
fun main() {
    check(Open().total() == 11)
    check(Closed().total() == 22)
    check(Ignore().total() == 0)
}
