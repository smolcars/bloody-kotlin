// NAMES:
// ONLY OURS: Main.kt:8:5: warning: RETURN_VALUE_NOT_USED
val LIST: List<Int> get() = TODO()
fun f1(): String = (LIST.
)
fun f2() = (LIST.
).size
fun f3(): Int = listOf(1).
fun f4() {
    listOf(LIST.map { it }.
    .forEach { })
}
