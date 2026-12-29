// REJECT: ambig
// The member takes any function, and the variable isn't called although it would tell which `over` is meant.
fun over(x: Int) = 1
fun over(x: String) = 2
class A { fun block(f: Any) = "member" }
fun test(a: A, block: A.((Int) -> Int) -> String) = a.block(::over)
fun main() { println(test(A()) { "variable" }) }
