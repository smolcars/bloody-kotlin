// REJECT: 1:36: type mismatch: inferred type is String? but Any was expected
fun message(text: String?) { error(run { text }) }
fun main() {}
