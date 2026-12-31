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

// CASE: beside a lambda that returns the type
interface A
interface B
class M {
    fun <X> take(a: () -> X, p: Int = 0, f: (X, X) -> Int) = "member"
    fun <X : List<Int>> bounded(a: Int, p: Int = 0, f: (X) -> X) = "member"
    fun <X> same(a: Int, p: Int = 0, f: (X, X) -> X) = "member"
}
fun first(m: M, take: M.(() -> Int, (Int, String) -> Int) -> String) = m.take({ 1 }) { a: Int, b: String -> 1 }
fun second(m: M, take: M.(() -> Int, (Int, Int) -> Int) -> String) = m.take({ 1 }) { a: Int, b: Int -> 1 }
fun third(m: M, take: M.(() -> A, (A, B) -> Int) -> String) = m.take({ TODO() }) { a: A, b: B -> 1 }
fun fourth(m: M, bounded: M.(Int, (Int) -> Int) -> String) = m.bounded(1) { a: Int -> a }
fun fifth(m: M, same: M.(Int, (Int, String) -> Int) -> String) = m.same(1) { a: Int, b: String -> 1 }
fun main() {
    println(first(M()) { _, _ -> "value" })
    println(second(M()) { _, _ -> "value" })
    println(third(M()) { _, _ -> "value" })
    println(fourth(M()) { _, _ -> "value" })
    println(fifth(M()) { _, _ -> "value" })
}
