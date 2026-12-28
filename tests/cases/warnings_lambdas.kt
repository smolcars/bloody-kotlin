// CASE: deprecated use in a named anonymous function argument
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
@Deprecated(fun box() = foo)
fun foo()
// CASE: a reflection call whose lambda's parameter isn't inferred
// NAMES:
// ONLY JETBRAINS: Main.kt:3:11: warning: NO_REFLECTION_IN_CLASS_PATH
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo(action: (Int) -> Unit) {}
fun f() {
    ::foo.call({ x -> x })
    ::foo.call({ x: Int -> x })
}
// CASE: no empty intersection of a call whose argument doesn't fit
// NAMES:
fun <T, R, C : MutableCollection<in R>> Array<out T>.into(result: C, f: (T) -> R): C = result
fun Array<Int>.ints(): IntArray = into(IntArray(size), { it })
fun Array<Int>.list(): ArrayList<Int> = into(ArrayList<Int>(size), { it })
// CASE: unchecked cast
// NAMES:
fun <T> f(a: Any, l: List<*>, c: Collection<String>, s: String, m: Any, n: Any, o: Any, p: Any, q: Any): T {
    a as List<String>
    l as List<Int>
    m as? Map<String, Int>
    n as List<*>
    o as List<Any?>
    c as List<String>
    s as Comparable<String>
    p as Array<String>
    q as (Int) -> String
    return null as T
}
inline fun <reified R> g(a: Any) = a as R
fun <T> h(a: Any, t: T?) {
    a as T
    t as T
}
