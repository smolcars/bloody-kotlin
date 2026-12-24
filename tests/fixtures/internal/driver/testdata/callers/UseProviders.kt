import introspection.*
fun main() {
    val values = listOf(Element("abc"))
    check(values.withKey { it == "abc" }.size == 1)
    check(values.keys.single()=="abc")
}
