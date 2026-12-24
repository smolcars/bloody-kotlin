class Saved {
    @Suppress("UNCHECKED_CAST")
    operator fun <T> get(key: String): T? = 42L as T
}
fun main() {
    val saved = Saved()
    val x = saved["answer"] as Long?
    check(x == 42L)
}
