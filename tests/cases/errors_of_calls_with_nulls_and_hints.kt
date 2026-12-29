// CASE: nulls for a type without them
// NAMES:
// ONLY JETBRAINS: Main.kt:5:58: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:6:54: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:7:54: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:8:64: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:9:58: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:10:52: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:11:52: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:12:63: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:13:77: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:14:59: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:5:22: TYPE_MISMATCH
// ONLY OURS: Main.kt:6:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:7:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:8:22: TYPE_MISMATCH
// ONLY OURS: Main.kt:9:22: TYPE_MISMATCH
// ONLY OURS: Main.kt:10:19: TYPE_MISMATCH
// ONLY OURS: Main.kt:11:60: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:12:27: TYPE_MISMATCH
// ONLY OURS: Main.kt:13:22: TYPE_MISMATCH
// ONLY OURS: Main.kt:14:23: TYPE_MISMATCH
fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
fun <T> id(x: T): T = x
fun <T> later(f: () -> T): T = f()
class Box<T>(val v: T)
fun n1(s: String?) { same({ x: String -> println(x) }, { s }) }
fun n2() { same({ x: List<String> -> println(x) }, { listOf(null) }) }
fun n3() { same({ x: List<Number> -> println(x) }, { listOf(1, null) }) }
fun n4(s: String?) { same({ x: List<String> -> println(x) }, { listOf(s) }) }
fun n5(s: String?) { same({ x: String -> println(x) }, { id(s) }) }
fun n6(n: Int?) { same({ x: Int -> println(x) }, { n }) }
fun n7(n: Int?) { same({ x: Int -> println(x) }, { later { n } }) }
fun n8(b: Box<String?>) { same({ x: String -> println(x) }, { b.v }) }
fun n9(s: String?) { same({ x: Map<String, List<String>> -> println(x) }, { mapOf("a" to listOf(s)) }) }
fun n10(c: Boolean) { same({ x: String -> println(x) }, { if (c) "a" else null }) }
// CASE: a wrong call where a type is expected
// NAMES:
// ONLY JETBRAINS: Main.kt:12:12: warning: INFERRED_TYPE_VARIABLE_INTO_EMPTY_INTERSECTION_WARNING
// ONLY JETBRAINS: Main.kt:18:28: warning: INFERRED_TYPE_VARIABLE_INTO_EMPTY_INTERSECTION_WARNING
// ONLY JETBRAINS: Main.kt:5:73: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:6:74: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:7:63: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:8:47: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:9:45: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:10:45: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:11:51: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:12:42: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:14:49: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:15:56: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:16:22: NONE_APPLICABLE
// ONLY JETBRAINS: Main.kt:17:48: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:18:58: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:19:84: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:5:38: TYPE_MISMATCH
// ONLY OURS: Main.kt:5:38: INITIALIZER_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:39: TYPE_MISMATCH
// ONLY OURS: Main.kt:7:28: TYPE_MISMATCH
// ONLY OURS: Main.kt:8:17: TYPE_MISMATCH
// ONLY OURS: Main.kt:9:15: TYPE_MISMATCH
// ONLY OURS: Main.kt:9:15: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:10:15: TYPE_MISMATCH
// ONLY OURS: Main.kt:11:19: TYPE_MISMATCH
// ONLY OURS: Main.kt:12:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:12:49: TYPE_INFERENCE_ONLY_INPUT_TYPES_ERROR
// ONLY OURS: Main.kt:14:15: NONE_APPLICABLE
// ONLY OURS: Main.kt:14:17: TYPE_MISMATCH
// ONLY OURS: Main.kt:15:24: TYPE_MISMATCH
// ONLY OURS: Main.kt:15:24: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:16:24: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:17:14: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:17:16: TYPE_MISMATCH
// ONLY OURS: Main.kt:17:16: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:18:23: TYPE_MISMATCH
// ONLY OURS: Main.kt:19:43: TYPE_MISMATCH
// ONLY OURS: Main.kt:19:43: RETURN_TYPE_MISMATCH
class P; class Q
fun <T> ret(f: (T) -> Unit, g: () -> T): T = g()
fun <T> pass(f: () -> T): T = f()
fun w1() { val s: String = ret({ x: String -> println(x) }, { null }) }
fun w2(n: String?) { val s: String = ret({ x: String -> println(x) }, { n }) }
fun w3(n: String?) { val s: String? = ret({ x: String -> println(x) }, { n }) }
fun w4(n: String?): Any? = ret({ x: String -> println(x) }, { n })
fun w5(): Any = ret({ x: P -> println(x) }, { Q() })
fun w6(): P = ret({ x: P -> println(x) }, { Q() })
fun w7(): Q = ret({ x: P -> println(x) }, { Q() })
fun w8(n: Int?) = ret({ x: Int -> println(x) }, { n }) in 0..2
fun w9() = ret({ x: P -> println(x) }, { Q() }) in 0..2
fun w10() = pass { "a" } in 0..2
fun w11() = 1 + ret({ x: Int -> println(x) }, { "a" })
fun w12(n: Int?) = 1 + ret({ x: Int -> println(x) }, { n })
fun w13(n: Int?) = 1 + pass { n }
fun w14() = 1..ret({ x: Int -> println(x) }, { "a" })
fun w15(n: String?) = n ?: ret({ x: P -> println(x) }, { Q() })
fun w16(l: List<String?>): List<String> = ret({ x: List<String> -> println(x) }, { l })
// CASE: nulls for an interface or a function
// NAMES:
// ONLY JETBRAINS: Main.kt:2:68: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:3:56: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:6:68: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:7:58: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:2:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:3:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:6:19: TYPE_MISMATCH
// ONLY OURS: Main.kt:7:27: TYPE_MISMATCH
fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
fun s1() { same({ x: List<java.io.Serializable> -> println(x) }, { listOf(1, null) }) }
fun s2() { same({ x: List<Runnable> -> println(x) }, { listOf(null) }) }
fun s3() { same({ x: Runnable -> println(x) }, { null }) }
fun s4() { same({ x: () -> Unit -> println(x) }, { null }) }
fun s5(n: Int?) { same({ x: List<Comparable<*>> -> println(x) }, { listOf(n) }) }
fun <T : Any> s6(t: T?) { same({ x: T -> println(x) }, { t }) }
