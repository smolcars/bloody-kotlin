// A lambda converts to no `Comparable` of Kotlin's, which is no fun interface, though Java's has a single method.

// CASE: function value beside a member
// REJECT: type mismatch
fun <T> make(p: String = "p", f: () -> T) = f()
fun <T> id(x: T) = x
fun <T> either(a: () -> T, b: () -> T): T = a()
fun text(f: () -> (() -> Int)) = "t" + f()()
fun note(s: String) { print("$s ") }
fun show(x: Any?): String = when (x) { is Function0<*> -> "f" + show(x()); is List<*> -> x.joinToString { show(it) }; is Unit -> "U"; is String -> "s$x"; is Long -> "L$x"; is Int -> "I$x"; is Double -> "D$x"; null -> "null"; else -> "o" }
class M { fun take(x: () -> Any) = "member0 " + show(x) }
fun go(n: String?, take: M.(Comparable<Long>) -> String): Any? = M().run { this.take(if (id(true)) make { if (id(false)) { { 1 } } else { { 2 } } } else run { 5 }) }
fun main() { println(go(null) { "value " + show(it) }) }

// CASE: function value beside a member, short
// REJECT: type mismatch
class M { fun take(x: () -> Any) = "member" }
fun go(b: Boolean, take: M.(Comparable<Long>) -> String) = M().take(if (b) run { if (b) { { 1 } } else { { 2 } } } else run { 5 })
fun main() = println(go(true) { "value" })

// CASE: lambda
// REJECT: type mismatch
fun take(x: Comparable<Long>) = "$x"
fun main() = println(take({ 1 }))

// CASE: lambda that a lambda gives
// REJECT: type mismatch
fun take(x: Comparable<Long>) = "$x"
fun main() = println(take(run { { 1 } }))

// CASE: both in one program
// REJECT: type mismatch
fun cl(x: Comparable<Long>) = "cl"
fun main() { println(cl({ 1 })); println(cl(run { { 1 } })) }

// CASE: value, result and null
// REJECT: type mismatch
val value: Comparable<Long> = { 1 }
fun result(): Comparable<Long> = { 1 }
fun take(x: Comparable<Long>?) = "$x"
fun main() = println(take { 1 })

// CASE: function value
// REJECT: type mismatch
fun take(x: Comparable<Long>) = "$x"
fun main() { val f: (Long) -> Int = { 1 }; println(take(f)) }

// CASE: typealias
// REJECT: type mismatch
typealias Rank = Comparable<Long>
fun take(x: Rank) = "$x"
fun main() = println(take { 1 })

// CASE: method of Java
// REJECT: type mismatch
// FILE: J.java
public class J { public static String take(Comparable<Long> x) { return "" + x; } }
// FILE: Main.kt
fun main() = println(J.take { 1 })

// CASE: annotation
// REJECT: type mismatch
fun take(x: Annotation) = "$x"
fun main() = println(take({ Deprecated::class.java }))

// CASE: annotation that a lambda gives
// REJECT: type mismatch
fun take(x: Annotation) = "$x"
fun main() = println(take(run { { Deprecated::class.java } }))

// CASE: interface that isn't a fun interface
// REJECT: type mismatch
interface Plain { fun rank(x: Long): Int }
fun take(x: Plain) = "$x"
fun main() = println(take { 1 })
