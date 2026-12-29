// CASE: the declared result isn't the one of the class's type argument
// NAMES:
class Box<T> { fun take(x: T) = 1; fun <R> both(x: T, y: R) = 1 }
class Two<R> { fun take(x: (Int) -> R) = 1 }
fun q1() = Box<(Int) -> Unit>().take(fun(i: Int): String = "$i")
fun q2() = Two<Unit>().take(fun(i: Int): String = "$i")
fun q3() = Box<(Int) -> Unit>().take(fun(i: Int) { })
fun q4() = Box<(Int) -> Int>().take(fun(i: Int) { })
fun q5() = Box<(Int) -> Int>().take(fun(i: Int) = "a")
fun q6(l: MutableList<String>) = l.removeIf(fun(x: String): String = x)
fun q7(l: MutableList<String>) = l.removeIf(fun(x: String) = x)
fun q8(l: MutableList<String>) = l.removeIf(fun(x: String): Boolean? = null)
fun q9(l: List<String>) = l.stream().filter(fun(x: String): String = x)
fun r1() = Box<(Int) -> Any>().take(fun(i: Int): String = "$i")
fun r2() = Box<(Int) -> Any>().take(fun(i: Int): String? = "$i")
fun r3() = Box<(Int) -> String>().both(fun(i: Int): String? = "$i", 1)
fun r4() = Box<((Int) -> String)?>().take(fun(i: Int): Int = 1)
fun r5() = Box<Any>().take(fun(i: Int): Int = 1)
fun r6() = Box<(Int) -> () -> String>().take(fun(i: Int): () -> Int = { 1 })
fun r7() = Box<suspend (Int) -> String>().take(fun(i: Int): Int = 1)
fun r8() = Box<Int.() -> String>().take(fun Int.(): Int = 1)
fun r9() = Box<(Int) -> String>().take(fun(i: String): String = i)
fun s1(l: MutableList<() -> Unit>) = l.add(fun(): Int = 1)
fun s2(l: MutableList<() -> Unit>) { l += fun(): Int = 1 }
fun s3(l: MutableList<() -> Unit>) { l += fun() = 1 }
fun s4(l: MutableList<() -> Unit>) = l.add(fun() = 1)
fun s5(l: MutableList<() -> Int>) = l.add(fun(): Nothing = throw Exception())
fun s6(f: (() -> Unit) -> Unit) = f(fun(): Int = 1)
fun s7(f: (() -> Unit) -> Unit) = f(fun() = 1)
// CASE: it isn't the one of the function value's parameter
// NAMES:
class T
fun two(block: T.((Int) -> Int) -> String) = T().block(fun(i: Int): String = "$i")
fun three(block: T.((Int) -> Int) -> String) = with(T()) { block(this, fun(i: Int): String = "$i") }
fun four(block: ((Int) -> Int) -> String) = block(fun(i: Int): String = "$i")
fun five(block: ((Int) -> Int) -> String) = with(T()) { block(fun(i: Int): String = "$i") }
fun <R> own(f: () -> R): R = f()
fun six(block: ((Int) -> Int) -> String) = own { block(fun(i: Int): String = "$i") }
fun seven(block: ((Int) -> Int) -> String): String { return own { block(fun(i: Int): String = "$i") } }
fun f8(x: (Int) -> Int) = 1
fun eight() = own { f8(fun(i: Int): String = "$i") }
// CASE: it isn't the one of the expected type
// NAMES:
// ONLY JETBRAINS: Main.kt:3:22: INITIALIZER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:4:51: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:7:30: INITIALIZER_TYPE_MISMATCH
// OTHER COLUMNS: Main.kt:6:47
fun <T> id(x: T): T = x
val a1: Array<() -> Unit> = arrayOf(fun(): Int = 1)
val a2: () -> Unit = id(fun(): Int = 1)
val a3: List<() -> Unit> = listOf(fun(): Int = 1, fun() {})
val a4: List<() -> Int> = listOf(fun(): Int = 1, fun() {})
fun a5(l: MutableList<() -> Unit>) = l.add(id(fun(): Int = 1))
val a6: List<() -> String> = listOf(fun(): Int = 1)
// CASE: it isn't the one of any function's parameter
// NAMES:
// ONLY JETBRAINS: Main.kt:4:12: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:4:5: NONE_APPLICABLE
// ONLY JETBRAINS: Main.kt:7:22: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:7:35: RETURN_TYPE_MISMATCH
fun a(r: () -> Unit) = "unit"
fun a(r: () -> Int, k: Int = 0) = "int"
fun main() {
    Thread(fun(): Int = 1)
    println(a(fun(): String = ""))
    println(a(fun(): Int? = 1))
    val r = Runnable(fun(): Int = 1)
    listOf(1).forEach(fun(x: Int): Int = 1)
}
