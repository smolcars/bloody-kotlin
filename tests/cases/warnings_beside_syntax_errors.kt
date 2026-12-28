// CASE: no error
// NAMES:
// ONLY OURS: a.kt:1:23: warning: UNNECESSARY_SAFE_CALL
// ONLY JETBRAINS: a.kt:1:21: warning: UNNECESSARY_SAFE_CALL
// FILE: a.kt
fun f(s: String) = s?.length
// FILE: Main.kt
fun g(): Int {
    val y = 1
    return y
}
// CASE: statement lost
// NAMES:
// OTHER COLUMNS: a.kt:1:23
// FILE: a.kt
fun f(s: String) = s?.length
// FILE: Main.kt
fun g(): Int {
    val y = 1
    return y
    1 +
}
// CASE: declaration lost
// NAMES:
// ONLY JETBRAINS: Main.kt:3:12: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: a.kt:1:21: warning: UNNECESSARY_SAFE_CALL
// FILE: a.kt
fun f(s: String) = s?.length
// FILE: Main.kt
fun g(: Int {
    val y = 1
    return y
}
