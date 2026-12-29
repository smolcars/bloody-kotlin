// CASE: wrong calls that end branches
// NAMES:
// ONLY JETBRAINS: Main.kt:6:51: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:7:69: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:8:69: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:9:84: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:13:51: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:14:80: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:15:79: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:16:75: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:18:79: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:19:90: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:20:72: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:21:83: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:7:33: warning: INFERRED_TYPE_VARIABLE_INTO_EMPTY_INTERSECTION_WARNING
// ONLY JETBRAINS: Main.kt:8:27: warning: INFERRED_TYPE_VARIABLE_INTO_EMPTY_INTERSECTION_WARNING
// ONLY JETBRAINS: Main.kt:15:43: warning: INFERRED_TYPE_VARIABLE_INTO_EMPTY_INTERSECTION_WARNING
// ONLY JETBRAINS: Main.kt:16:49: warning: UNUSED_EXPRESSION
// ONLY JETBRAINS: Main.kt:16:66: warning: UNUSED_EXPRESSION
// ONLY OURS: Main.kt:6:15: TYPE_MISMATCH
// ONLY OURS: Main.kt:7:33: TYPE_MISMATCH
// ONLY OURS: Main.kt:8:27: TYPE_MISMATCH
// ONLY OURS: Main.kt:9:48: TYPE_MISMATCH
// ONLY OURS: Main.kt:13:69: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:13:88: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:14:44: TYPE_MISMATCH
// ONLY OURS: Main.kt:15:43: TYPE_MISMATCH
// ONLY OURS: Main.kt:16:15: TYPE_MISMATCH
// ONLY OURS: Main.kt:18:43: TYPE_MISMATCH
// ONLY OURS: Main.kt:19:54: TYPE_MISMATCH
// ONLY OURS: Main.kt:20:31: TYPE_MISMATCH
// ONLY OURS: Main.kt:21:47: TYPE_MISMATCH
fun <T> ret(use: (T) -> Unit, make: () -> T): T { val made = make(); use(made); return made }
fun <T> later(make: () -> T): T = make()
fun act(run: () -> Unit) = run()

fun inBranches(isOn: Boolean, name: String?) {
    if (isOn) ret({ x: Int -> println(x + 1) }, { "a" })
    if (!isOn) println() else { ret({ x: Int -> println(x + 1) }, { "b" }) }
    when (isOn) { true -> ret({ x: String -> println(x.length) }, { name }); else -> {} }
    val any: Any? = when { !isOn -> 1; else -> ret({ x: Int -> println(x + 1) }, { "c" }) }
    println(any)
}
fun nested(isOn: Boolean) {
    if (isOn) ret({ x: Int -> println(x + 1) }, { if (isOn) later { "a" } else later { "b" } })
    if (isOn) act { println("in"); later { ret({ x: Int -> println(x + 1) }, { "c" }) } }
    if (isOn) { if (!isOn) println() else ret({ x: Int -> println(x + 1) }, { "d" }) }
    if (isOn) ret({ x: Int -> if (isOn) later { x } else later { 1 } }, { "e" })
}
fun atTheEnd(names: List<String>) = act { ret({ x: Int -> println(x + 1) }, { "a" }) }
fun forEachOf(names: List<String>) = names.forEach { ret({ x: Int -> println(x + 1) }, { it }) }
fun ofReceiver() { "".apply { ret({ x: Int -> println(x + length) }, { this }) } }
fun returned(isOn: Boolean): Any? = if (isOn) ret({ x: Int -> println(x + 1) }, { "a" }) else 1
