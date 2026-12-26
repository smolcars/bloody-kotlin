// REJECT: unresolved reference: declaringClass
// Enum's getDeclaringClass() is hidden, and is no property either.
enum class E { A }
fun main() = println(E.A.declaringClass)
