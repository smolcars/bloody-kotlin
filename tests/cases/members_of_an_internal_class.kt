// CASE: refused
// NAMES:
// FILE: lib/regular.kt
internal class HasInvoke1 {
    operator fun invoke() = 1
}
// FILE: Main.kt
private fun f1(h: HasInvoke1) = h()
private fun f2(h: HasInvoke1) = h.invoke()
private fun f3(h: HasInvoke1) = h.toString() + h.hashCode()
private fun f4(h: HasInvoke1) = h.equals(h)
// CASE: of a friend
// LIBRARY: friend
// FILE: lib/friend.kt
internal class HasInvoke {
    operator fun invoke() = 2
}
// FILE: Main.kt
fun main() {
    check(HasInvoke()() == 2)
    check(HasInvoke().invoke() == 2)
}
