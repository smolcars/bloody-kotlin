// REJECT: type mismatch
// The member takes the lambda as its last argument, so the function value isn't called, though only that takes an `Int`.
class Log { fun show(p: String = "member", f: () -> String) = p + f() }
fun read(show: Log.(() -> Int) -> String) = Log().show { 1 }

fun main() = println(read { "value" })
