// CASE: a lambda at the end of another one gets values that don't fit
// NAMES:
// Once the call around it is wrong, the lambda isn't given the parameters that are known.
// ONLY JETBRAINS: Main.kt:11:17: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:12:37: CANNOT_INFER_VALUE_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:13:53: UNRESOLVED_REFERENCE
// ONLY OURS: Main.kt:13:42: CANNOT_INFER_VALUE_PARAMETER_TYPE
// ONLY OURS: Main.kt:14:26: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:15:14: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:15:47: UNRESOLVED_REFERENCE
// ONLY OURS: Main.kt:15:32: CANNOT_INFER_VALUE_PARAMETER_TYPE
// OTHER COLUMNS: Main.kt:6:46 Main.kt:14:28
fun <T> later(f: () -> T): T = f()
fun <A, B> steps(first: A, next: (A) -> (A) -> B): B = next(first)(first)
fun <A, B> both(make: () -> (A) -> B, value: A): B = make()(value)
fun <A, B, C> three(a: A, f: (A) -> (B) -> C, b: B): C = f(a)(b)
fun member(): (Int) -> Int = later { { it.length } }
fun result(): (Int) -> String = later { { it + 1 } }
fun nullable(): (String?) -> Int = later { { it.length } }
fun fewer(): (Int, Int) -> Int = later { { it + 1 } }
fun more(): (Int) -> Int = later { { a, b -> a + b } }
fun deep(): (Int) -> (String) -> Int = later { { n -> { it.length + n.length } } }
fun unknown() = later { { it + 1 } }
fun fromFirst() = steps(3) { a -> { b -> a.length * b } }
fun fromFirstInner() = steps(3) { a -> { b -> a * b.length } }
fun fromLater() = both({ { it.size } }, 5)
fun last() = three(2, { a -> { b -> b.plus(a).size } }, 'c')
fun nullResult(): () -> String = later { { null } }
fun listed(): List<(Int) -> Int> = listOf(later { { it.length } }, later { { it - 1 } })
// CASE: smart casts and assignments in a lambda at the end of another one
// NAMES:
// A smart cast that a later assignment forbids is reported as one.
// ONLY JETBRAINS: Main.kt:5:85: UNRESOLVED_REFERENCE
// ONLY OURS: Main.kt:5:83: SMARTCAST_IMPOSSIBLE
// ONLY OURS: Main.kt:7:36: CANNOT_INFER_VALUE_PARAMETER_TYPE
class Cell(var v: Any?)
fun <T> later(f: () -> T): T = f()
fun <A, B> into(x: A, f: (A) -> (A) -> B): B = f(x)(x)
fun property(h: Cell): () -> Int = later { { if (h.v is String) h.v.length else 0 } }
fun changed(o: Any?): () -> Int { var x = o; val f = later { if (x is String) { { x.length } } else { { 0 } } }; x = 1; return f }
fun constant(): () -> Unit { val n = 1; return later { { n = 2 } } }
fun parameter() = into(1) { a -> { b -> a = b; a } }
fun missing(): () -> Int = later { val s: String? = null; { s.length } }
fun wrongReturn(): () -> Int = later { l@{ if (true) return@l "a"; 1 } }
fun leaves(): () -> Int = later { { return 1 } }
fun receiver(): String.() -> Int = later { { size } }
fun nothing(b: Boolean): Int { val f = later { { val n: Int; if (b) n = 1; n } }; return f() }
