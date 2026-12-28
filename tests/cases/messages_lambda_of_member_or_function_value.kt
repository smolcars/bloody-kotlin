// MESSAGES:
// The lambda of a call that a member and a function value of the same name could take reports its warnings once.
class Member { fun block(a: Int, f: (Int) -> Int) = f(a) }
class Value { fun block(a: String, f: (Int) -> Int) = f(1) }
fun member(xs: List<Member>, block: Member.(Int, (Int) -> Int) -> Int) = xs[0].block(1) { i -> i!! + 1 }
fun value(xs: List<Value>, block: Value.(Int, (Int) -> Int) -> Int) = xs[0].block(1) { i -> i!! + 1 }
fun inReceiver(xs: List<Value>, block: Value.(Int, (Int) -> Int) -> Int) = xs.map { it!! }.first().block(1) { i -> i + 1 }
fun inArgument(xs: List<Value>, block: Value.(Int, (Int) -> Int) -> Int) = xs[0].block(1.let { it!! }) { i -> i + 1 }

fun main() {}
