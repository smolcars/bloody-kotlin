// CASE: call
class Failure(val code: Int) : Exception()
fun fetch(): List<String> = listOf("entry")
fun values() = try { fetch() } catch (e: Failure) { if (e.code == 404) emptyList() else throw e }
fun main() { check(values().single() == "entry") }
// CASE: lambdas
fun consume(rows: List<(Boolean) -> Unit>) = rows.forEach { it(true) }
fun main() {
    var count = 0
    consume(listOfNotNull(
        { d -> if (d) count++ },
        if (count == 0) ({ d -> if (d) count++ }) else null,
    ))
    check(count == 2)
}
