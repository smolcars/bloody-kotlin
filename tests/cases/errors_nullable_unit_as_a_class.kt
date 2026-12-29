// OPTIONS: -Xrender-internal-diagnostic-names
// CASE: when with a branch too few
// NAMES:
fun f(saved: Unit?) = when (saved) { kotlin.Unit -> 1 }
fun g(saved: Unit?) = when (saved) { is Unit -> 1 }
fun h(saved: Unit?) = when (saved) { null -> 1 }
// CASE: comparisons and casts that never hold
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f(saved: Unit?) = listOf(saved == "a", saved == 1, saved === "a", "a" == saved)
fun g(saved: Unit?) = listOf(saved is String, saved is Comparable<*>, saved as? String, saved as String)
fun h(saved: Unit?, runnable: Runnable) = listOf(saved == runnable, saved is Runnable)
// CASE: types that don't fit
// NAMES:
val saved: Unit? = null
val a: Unit = saved
val b: Any = saved
val c: String? = saved
val d: Comparable<*>? = saved
val e: List<Unit> = listOf(saved)
fun f() = saved.missing() + saved?.missing() + saved.missing
// CASE: extending and creating Unit
// NAMES:
// ONLY OURS: Main.kt:1:11: SUPERTYPE_NOT_A_CLASS_OR_INTERFACE
// ONLY JETBRAINS: Main.kt:1:11: SINGLETON_IN_SUPERTYPE
// ONLY JETBRAINS: Main.kt:1:11: UNRESOLVED_REFERENCE
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class A : Unit()
val a = Unit()
fun <T : Unit> f(t: T) = t
// CASE: warnings
// NAMES:
fun f(saved: Unit?): Int {
    saved.toString()
    saved?.toString()
    saved!!
    if (saved is Unit) return 1
    saved as Unit
    return if (saved != null) 2 else 3
}
fun g(saved: Unit) = saved?.toString() ?: "a"
