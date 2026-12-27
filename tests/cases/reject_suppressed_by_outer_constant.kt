// REJECT: Main.kt:10:35:
// The object's DIAG is another diagnostic's name.
const val DIAG = "DEPRECATION_ERROR"

@Deprecated("gone", level = DeprecationLevel.ERROR)
fun old() {}

object Example {
    const val DIAG = "UNUSED_VARIABLE"

    @Suppress((DIAG)) fun use() { old() }
}
