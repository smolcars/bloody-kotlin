// The member takes the argument as its parameter wants it, so the function value isn't called, though only that returns a `String`.
fun <T> make(p: String = "p", f: () -> T) = f()
class Box<T>(val item: T)

// CASE: number
// REJECT: type mismatch
class Echo { fun take(x: Long) = x }
fun read(take: Echo.(Any) -> String): String = Echo().take(make { 1 })
fun main() = println(read { "value" })

// CASE: class
// REJECT: type mismatch
class Echo { fun take(x: Box<Any>) = x }
fun read(take: Echo.(Any) -> String): String = Echo().take(Box(make { "a" }))
fun main() = println(read { "value" })

// CASE: lambda that a lambda gives
// kotlinc checks it after it has chosen the member.
// REJECT: type mismatch
class Echo { fun take(x: Int) = "member $x" }
fun read(take: Echo.(Any) -> String): String = Echo().take(make { { 1 } })
fun main() = println(read { "value" })

// CASE: lambda that a lambda gives, for one of two members
// REJECT: ambiguous
class Echo { fun take(x: Int) = "member $x"; fun take(x: () -> Int) = "member ${x()}" }
fun read(take: Echo.(Any) -> String): String = Echo().take(make { { 1 } })
fun main() = println(read { "value" })

// CASE: number for a value that takes a Unit
// REJECT: type mismatch
class Echo { fun take(x: String) = "member $x" }
fun read(take: Echo.(Unit) -> String): String = Echo().take(if (listOf(1).size == 1) make { 1 } else make { 2 })
fun main() = println(read { "value $it" })
