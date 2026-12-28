// REJECT: unresolved reference: it
interface A : MutableList<Int.() -> String>
interface B : MutableList<Int.() -> String>
fun f(c: Boolean, a: A, b: B) {
    val x = if (c) a else b
    x.add { it.toString() }
}
fun main() {}
