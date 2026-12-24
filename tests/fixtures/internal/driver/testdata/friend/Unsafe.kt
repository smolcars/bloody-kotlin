package sample.tools
fun bad() {
    var raw: String? = "known"
    val store = Store({ raw }, { raw = null })
    store.save()
    check(raw.contains("known")) // ERROR only safe
}
