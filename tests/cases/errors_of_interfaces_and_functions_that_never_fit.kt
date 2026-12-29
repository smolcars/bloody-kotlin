// CASE: interfaces, functions and nothing
// NAMES:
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
