// NAMES:
// ONLY OURS: Main.kt:3:11: UNSUPPORTED_FEATURE
// ONLY JETBRAINS: Main.kt:3:5: UNSUPPORTED_FEATURE
annotation class Anno
fun t() {
    @Anno typealias B1 = Anno
    val b = @Anno typealias B = Anno
}
