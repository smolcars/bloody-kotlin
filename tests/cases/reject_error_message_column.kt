// REJECT: 1:39: type mismatch: inferred type is String? but Any was expected
fun f(a: String?, b: String?) { error(a ?: b) }
fun main() {}
