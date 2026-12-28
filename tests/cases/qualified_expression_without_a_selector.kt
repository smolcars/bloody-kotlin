// OPTIONS: -Xrender-internal-diagnostic-names
// REJECT: [RETURN_TYPE_MISMATCH]
// REJECT: [SYNTAX]
// REJECT: [INFIX_MODIFIER_REQUIRED]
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
