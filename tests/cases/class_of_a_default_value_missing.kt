// NAMES:
// FILE: hidden/base.kt
@JvmInline
value class V(val value: String)
// FILE: lib/mid.kt
class C(val v: V = V("d"))
fun f(a: Int, v: V = V("d")) {}
// FILE: Main.kt
fun main() {
    C()
    f(1)
}
