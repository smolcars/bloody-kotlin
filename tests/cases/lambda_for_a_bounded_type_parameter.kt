// CASE: another number of parameters
// REJECT: expected 2 parameters
class M { fun <T : (Int, Int) -> Int> take(f: T) = "member" }
fun go(take: M.(() -> Int) -> String) = M().take({ 1 })
fun main() = println(go { "value" })

// CASE: another number of parameters, after a default
// REJECT: expected 2 parameters
class M { fun <T : (Int, Int) -> Int> take(p: () -> Int = { 1 }, f: T? = null) = "member" }
fun go(take: M.(() -> Int) -> String) = M().take { 1 }
fun main() = println(go { "value" })

// CASE: function reference
// REJECT: cannot infer type for type parameter
// REJECT: but KFunction0<Int> was expected
class M { fun <T : kotlin.reflect.KFunction0<Int>> take(p: () -> Int = { 1 }, f: T? = null) = "member" }
fun go(take: M.(() -> Int) -> String) = M().take { 1 }
fun main() = println(go { "value" })

// CASE: beside a function of a library
// REJECT: expected 2 parameters
fun <T : (Int, Int) -> Int> repeat(times: Long, p: () -> Int = { 1 }, f: T? = null) { println("own $times") }
fun main() { repeat(run({ 2 })) { x: Int -> x } }

// CASE: no function
class M { fun <U : Number, T : U> take(p: () -> Int = { 1 }, f: T? = null) = "member" }
fun go(take: M.((Int) -> Int) -> String) = M().take { x: Int -> x }
fun main() = println(go { "value" })

// CASE: fits
class M { fun <U : (Int) -> Int, T : U> take(p: String = "", f: T) = "member ${f(1)}" }
fun go(take: M.((Int) -> Int) -> String) = M().take { x: Int -> x }
fun main() = println(go { "value" })
