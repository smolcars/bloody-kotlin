package sample.tools

fun sort(key: String): String = "test:" + key
fun transform(x: Int) = x + 1
fun main() {
    check(sample.tools.sort("abc") == "test:abc")
    check(sample.tools.transform(3) == 4)
    check(sample.tools.transform("abcd") { it.reversed() } == "dcba")
}
