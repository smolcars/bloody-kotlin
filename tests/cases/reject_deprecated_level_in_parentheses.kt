// REJECT: Main.kt:3:14: 'old' is deprecated with level ERROR
@Deprecated("gone", level = (DeprecationLevel.ERROR)) fun old() {}

fun main() = old()
