// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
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
