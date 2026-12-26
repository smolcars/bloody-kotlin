// REJECT: cannot be invoked as a function
// Enum's name() is the property name.
enum class E { A }
fun main() = println(E.A.name())
