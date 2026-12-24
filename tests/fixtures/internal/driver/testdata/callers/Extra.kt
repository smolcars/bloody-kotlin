package introspection
fun <T: Unrelated> List<T>.withKey(test: (String)->Boolean) = filter { test(it.label) }
val <T: Unrelated> List<T>.keys get() = map { it.label }
