fun render(xs: List<String>) = """${xs.joinToString("") { x ->
    val last = x.substringAfterLast('/')
    val text = last.trim()
    if (text.isEmpty()) "-" else text
}}"""
fun main() { check(render(listOf("a/b", "/")) == "b-") }
