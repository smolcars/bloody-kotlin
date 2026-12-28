// The warnings kotlinc 2.5.0 reports with -Xuse-fir-experimental-checkers
// (not -Wextra) of the empty ranges of
// constants below, as TestWarningsEmptyRange reads them: each line ends
// with a comment naming the warnings it reports, if any. They follow its
// EmptyRangeChecker and the test extraCheckers/emptyRangeChecker of its
// diagnostics tests.
@file:Suppress("UNUSED_VARIABLE")

fun ranges(v: Int, c: Char) {
    for (i in 2..1) {} // EMPTY_RANGE
    for (i in 1..1) {}
    val a = 10..0 // EMPTY_RANGE
    if (v in -5 until -5) {} // EMPTY_RANGE
    if (v in 1 until 2) {}
    if (c in 'b'..'a') {} // EMPTY_RANGE
    if (0.0F in 0.02F..0.01F) {} // EMPTY_RANGE
    if (0.0 in 0.0..<0.0) {} // EMPTY_RANGE
    for (i in 1 downTo 2) {} // EMPTY_RANGE
    for (i in 2 downTo 1) {}
    for (i in 0..<-1) {} // EMPTY_RANGE
    for (i in v..1) {}
    val d = 1L..2L
    val e = 2L..1L // EMPTY_RANGE
}
// CASE: with -Wextra
// NAMES: -Wextra
// CASE: with -Xuse-fir-experimental-checkers
// NAMES: -Xuse-fir-experimental-checkers
// ONLY OURS: Main.kt:10:15: warning: EMPTY_RANGE
// ONLY OURS: Main.kt:12:13: warning: EMPTY_RANGE
// ONLY OURS: Main.kt:13:14: warning: EMPTY_RANGE
// ONLY OURS: Main.kt:15:14: warning: EMPTY_RANGE
// ONLY OURS: Main.kt:16:17: warning: EMPTY_RANGE
// ONLY OURS: Main.kt:17:16: warning: EMPTY_RANGE
// ONLY OURS: Main.kt:18:15: warning: EMPTY_RANGE
// ONLY OURS: Main.kt:20:15: warning: EMPTY_RANGE
// ONLY OURS: Main.kt:23:13: warning: EMPTY_RANGE
