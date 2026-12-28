// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo() {
    when (val local: List<String> field = mutableListOf()) {
        else -> "2"
    }
    val (a, b)
}
