// REJECT: 2:45: type mismatch: inferred type is String? but Any was expected
fun text(): String? = null
fun main() { val s: String? = text(); error(s) }
