// REJECT: ambigu
fun f(b: (Int, Int) -> Any) = "2 " + b(1, 2)
fun f(b: (Int, Int, Int) -> Any) = "3 " + b(1, 2, 3)
fun set(a: Int, b: Int, c: Int) = "top"
class Q { fun set(a: Int, b: Int) = "member"; fun a() = f(::set) }
fun main() = println(Q().a())
