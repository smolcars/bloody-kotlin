// Where paths meet, K2 forgets the class that `is` ruled out before if one of them checked for another one: its values may be of both.
// CASE: a check for another class
// REJECT: exhaustive
sealed interface S
interface Loud
class A : S
class B : S, Loud
class C : S
fun f(s: S): String {
    if (s is A) return "a"
    if (s is Loud) print("loud ")
    return when (s) { is B -> "b"; is C -> "c" }
}
fun main() { println(f(B())) }
// CASE: a branch that rules out more
// REJECT: exhaustive
sealed interface S
class A : S
class B : S
class C : S
fun f(s: S, c: Boolean): String {
    if (s is A) return "a"
    if (c) { if (s is B) return "b" }
    return when (s) { is B -> "b"; is C -> "c" }
}
fun main() { println(f(C(), true)) }
// CASE: a branch for several classes
// REJECT: exhaustive
sealed interface S
class A : S
class B : S
class C : S
fun f(s: S): String {
    if (s is B) return "b"
    when (s) { is A, is B -> print("a or b: "); else -> print("c: ") }
    return when (s) { is A -> "a"; is C -> "c" }
}
fun main() { println(f(A())) }
// CASE: in a branch for several classes
// REJECT: exhaustive
sealed interface S
class A : S
class B : S
class C : S
fun f(s: S): String {
    if (s is B) return "b"
    return when (s) { is A, is B -> when (s) { is A -> "a" }; is C -> "c" }
}
fun main() { println(f(A())) }
// CASE: a Boolean that is null on one path
// REJECT: exhaustive
fun f(b: Boolean?): String {
    if (b == true) return "true"
    if (b != null) print("not null ")
    return when (b) { false -> "false"; null -> "null" }
}
fun main() { println(f(false)) }
