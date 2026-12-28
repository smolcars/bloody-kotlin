// MESSAGES: -Xrender-internal-diagnostic-names
// FILE: a.kt
val other: Int = "s"
val escape = "\q"
// FILE: b.kt
val first: Int = "s"
fun f() { println("\q") }
val last: Int = "s"
