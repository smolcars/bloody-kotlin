import model.parse
import model.entries

enum class State { START, END }
fun main() {
    val read = parse(State.START)
    check(read("END") == State.END)
    check(read("other") == State.START)
    check(entries<State>()().toList() == State.entries)
}
