// CASE: interfaces, functions and nothing
// NAMES:
// ONLY JETBRAINS: Main.kt:5:75: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:6:67: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:7:61: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:8:85: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:9:55: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:10:85: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:11:71: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:12:49: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:13:55: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:14:75: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:15:93: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:16:81: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:17:76: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:18:55: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:19:73: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:20:77: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:21:75: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:22:79: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:5:32: TYPE_MISMATCH
// ONLY OURS: Main.kt:6:18: TYPE_MISMATCH
// ONLY OURS: Main.kt:7:18: TYPE_MISMATCH
// ONLY OURS: Main.kt:8:22: TYPE_MISMATCH
// ONLY OURS: Main.kt:9:17: TYPE_MISMATCH
// ONLY OURS: Main.kt:10:27: TYPE_MISMATCH
// ONLY OURS: Main.kt:11:27: TYPE_MISMATCH
// ONLY OURS: Main.kt:12:14: TYPE_MISMATCH
// ONLY OURS: Main.kt:13:22: TYPE_MISMATCH
// ONLY OURS: Main.kt:14:42: TYPE_MISMATCH
// ONLY OURS: Main.kt:15:41: TYPE_MISMATCH
// ONLY OURS: Main.kt:16:23: TYPE_MISMATCH
// ONLY OURS: Main.kt:17:24: TYPE_MISMATCH
// ONLY OURS: Main.kt:18:18: TYPE_MISMATCH
// ONLY OURS: Main.kt:19:28: TYPE_MISMATCH
// ONLY OURS: Main.kt:20:28: TYPE_MISMATCH
// ONLY OURS: Main.kt:21:38: TYPE_MISMATCH
// ONLY OURS: Main.kt:22:36: TYPE_MISMATCH
open class A
class Inv<T>(var v: T)
fun <T> same(use: (T) -> Unit, make: () -> T) { use(make()) }

fun text(text: CharSequence) = same({ x: String -> println(x.length) }, { text })
fun anObject() = same({ x: CharSequence -> println(x.length) }, { A() })
fun compared() = same({ x: Comparable<*> -> println(x) }, { A() })
fun comparedWith() = same({ x: Comparable<String> -> println(x.compareTo("a")) }, { listOf(1) })
fun nothing() = same({ x: Nothing? -> println(x) }, { "a" })
fun nothingFromNumber() = same({ x: Nothing? -> val s: String? = x; println(s) }, { 1L })
fun <T> parameter(t: T) = same({ x: Any -> println(x.hashCode()) }, { t })
fun runs() = same({ x: Runnable -> x.run() }, { A() })
fun fromRunnable() = same({ x: Int -> println(x) }, { Runnable { } })
fun fromComparable(c: Comparable<Int>) = same({ x: Int -> println(x) }, { c })
fun listOfText(l: List<CharSequence>) = same({ x: List<String> -> println(x[0].length) }, { l })
fun listOfObjects() = same({ x: List<CharSequence> -> println(x[0].length) }, { listOf(A()) })
fun listOfCompared() = same({ x: List<Comparable<*>> -> println(x[0]) }, { listOf(A()) })
fun function() = same({ run: () -> Unit -> run() }, { "a" })
fun functionFromNumber() = same({ run: () -> Any -> println(run()) }, { 1 })
fun functionFromObject() = same({ run: (Int) -> Int -> println(run(1)) }, { A() })
fun numberFromFunction(f: () -> A) = same({ x: Int -> println(x + 1) }, { f })
fun textFromFunction(f: () -> A) = same({ x: String -> println(x.length) }, { f })
