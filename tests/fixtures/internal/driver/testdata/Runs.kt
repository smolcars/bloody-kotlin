fun main() {
    val chunks = mutableListOf<MutableList<Int>>()
    for (day in listOf(1,2,5)) {
        val run = chunks.lastOrNull()
        if (run != null && day - run.last() < 2) run += day else chunks += mutableListOf(day)
    }
    check(chunks.size == 2)
}
