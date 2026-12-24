fun field(name: String) = "[$name]"
class Record {
    val text: String get() = field("a")
    val value: (String) -> String = { it + "!" }
        get() = { field.invoke(it) }
}
fun main() {
    check(Record().text == "[a]")
    check(Record().value("b") == "b!")
}
