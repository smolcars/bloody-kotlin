class W<T>(val t: T)
fun <T : Any> T.weak(): W<T> = W(this)
fun <T : Any> weakOf(t: T): W<T> = W(t)
class C
class E
fun a(h: W<Any>, c: C) = println("c")
fun a(h: W<Any>, c: E) = println("e")
fun d(h: MutableList<Any>, c: C) = println("c")
fun d(h: MutableList<Any>, c: E) = println("e")
fun main() {
    a(weakOf(""), C())
    a("".weak(), E())
    d(mutableListOf(""), C())
    d(arrayListOf(1, 2), E())
}
