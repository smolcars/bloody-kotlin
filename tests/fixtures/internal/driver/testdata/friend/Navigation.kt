package sample.tools
fun main() {
    val start = Tab.A
    val links: Map<String, Pair<Key, List<Key>>> = mapOf(
        "next" to (Tab.B to listOf(start, Tab.B)),
        "detail" to (Page("q") to listOf(start, Tab.B, Page("q"))),
        "extra" to (Detail("extra") to listOf(start, Tab.A, Detail("extra"))),
        "root" to (start to listOf(start)),
    )
    check(links.getValue("detail").second.size == 3)
}
