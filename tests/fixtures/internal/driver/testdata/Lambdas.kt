fun consume(rows: List<(Boolean) -> Unit>) = rows.forEach { it(true) }
fun main() {
    var count = 0
    consume(listOfNotNull(
        { d -> if (d) count++ },
        if (count == 0) ({ d -> if (d) count++ }) else null,
    ))
    check(count == 2)
}
