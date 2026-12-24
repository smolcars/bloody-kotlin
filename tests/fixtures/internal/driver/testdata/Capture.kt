import library.setup

class Storage(var seen: String = "")
fun effect(state: Storage, id: String) = setup {
    fun hidden() { state.seen = id }
    later { hidden() }
}

fun main() {
    val s = Storage()
    val call = effect(s, "passed")
    check(s.seen == "")
    call.run()
    check(s.seen == "passed")
}
