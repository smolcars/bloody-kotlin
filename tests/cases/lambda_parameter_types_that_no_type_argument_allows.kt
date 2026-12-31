// CASE: another class
class M { fun <X> take(p: String = "", f: (Pair<X, X>) -> X) = "member" }
fun go(take: M.((Int) -> Int) -> String) = M().take { x: Int -> x }
fun main() = println(go { "value" })

// CASE: another class for a parameter that must be given
class M { fun <X> take(f: (List<X>) -> Int) = "member" }
fun go(take: M.((Int) -> Int) -> String) = M().take { x: Int -> x }
fun main() = println(go { "value" })

// CASE: another type in a class
class M { fun <X> take(p: String = "", f: (List<Pair<X, X>>) -> Int) = "member" }
fun go(take: M.((List<Int>) -> Int) -> String) = M().take { x: List<Int> -> 1 }
fun main() = println(go { "value" })

// CASE: type that no value has
class M { fun <X> take(p: String = "", f: (X, X) -> Int) = "member" }
fun go(take: M.((Int, String) -> Int) -> String) = M().take { x: Int, y: String -> 1 }
fun main() = println(go { "value" })

// CASE: type that no value has, without another function
class M { fun <X> take(p: String = "", f: (X, X) -> Int) = "member" }
fun main() = println(M().take { x: Int, y: String -> 1 })

// CASE: type that no value has, beside a function of a library
fun <X> setOf(a: Comparable<X>, b: Comparable<X>) = "own"
fun main() = println(setOf(run { 1 }, run { "a" }))

// CASE: supertype
class M { fun <X> take(p: String = "", f: (List<X>) -> X) = "member" }
fun go(take: M.((Iterable<Int>) -> Int) -> String) = M().take { x: Iterable<Int> -> 1 }
fun main() = println(go { "value" })

// CASE: without another function
// REJECT: expected parameter of type Pair<X, X>
class M { fun <X> take(f: (Pair<X, X>) -> X) = "member" }
fun main() = println(M().take { x: Int -> x })
