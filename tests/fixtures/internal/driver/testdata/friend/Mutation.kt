package sample.tools
fun main() {
    var value: String? = null
    value = "initial"
    val store = Store({ value }, { value = it })
    store.save()
    check(value.contains("updated"))
}
