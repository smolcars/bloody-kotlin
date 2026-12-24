class Failure(val code: Int) : Exception()
fun fetch(): List<String> = listOf("entry")
fun values() = try { fetch() } catch (e: Failure) { if (e.code == 404) emptyList() else throw e }
fun main() { check(values().single() == "entry") }
