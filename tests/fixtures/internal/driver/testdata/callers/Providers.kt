package introspection
interface Provider { val key: String }
interface Unrelated { val label: String }
class Element(override val key: String): Provider
fun <T: Provider> List<T>.withKey(test: (String)->Boolean) = filter { test(it.key) }
val <T: Provider> List<T>.keys get() = map { it.key }
