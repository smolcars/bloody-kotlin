// OPTIONS: -jvm-default=disable
// A class and the `DefaultImpls` of an interface call the bodies of all members that they inherit.
interface I<T> { val <U : T> U.n: T get() = this; fun <U : T> f(u: U): T = u }
class C : I<String>
fun <T> read(i: I<T>, x: T): T = with(i) { f(x.n) }

interface Texts { fun f(xs: List<String>): String = "texts ${xs.size}"; val List<String>.n: String get() = "text" }
interface Numbers { fun f(xs: List<Int>): Int = xs.sum(); val List<Int>.n: Int get() = 1 }
interface Both : Texts, Numbers
class OfBoth : Both

fun main() {
    println(read(C(), "a"))
    val both: Both = OfBoth()
    println("${both.f(listOf("a"))} ${both.f(listOf(3))}")
    println(with(both) { "${listOf("a").n} ${listOf(1).n}" })
    println(Class.forName("Both\$DefaultImpls").declaredMethods.map { "${it.name} ${it.returnType.simpleName}" }.sorted())
}
