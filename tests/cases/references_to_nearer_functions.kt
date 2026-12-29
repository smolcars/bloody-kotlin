// CASE: before a property of the class or the file
fun <R> run2(f: () -> R) = f()
fun text(f: () -> String) = f()
fun number(f: () -> Int) = f()
fun top() = "function of the file"
val member = "property of the file"
val local = "property of the file"
class C {
    val local = "property"
    val top = "property"
    fun member() = "member"
    fun a(): String {
        fun local() = "local"
        val f = ::local
        val g: () -> String = ::local
        return run2(::local) + ", " + text(::local) + ", " + f() + ", " + g() + ", " + lazy(::local).value + ", " + run(::local)
    }
    fun b(): String {
        fun local() = "local"
        return with("text") { run2(::local) + ", " + run { text(::local) } } + ", " + this.run { text(::local) }
    }
    fun c() = run2(::top) + ", " + text(::top) + ", " + run2(::member) + ", " + text(::member) + ", " + run(::member)
    fun d(): Int {
        fun local() = 5
        val sum: Int = run2(::local)
        return sum + number(::local) + listOf(1).map { run2(::local) }.sum()
    }
    fun e() = with("text") { text(::member) + ", " + text(::top) + ", " + run2(::member) }
    val f = ::member
    inner class I { fun a() = text(::member) + ", " + text(::top) + ", " + text(::local) }
}
fun f(): String {
    fun local() = "local"
    return run2(::local) + ", " + text(::local) + ", " + text(::member)
}
fun main() {
    val c = C()
    println(c.a())
    println(c.b())
    println(c.c())
    println("${c.d()}, ${c.e()}, ${c.f()}, ${c.I().a()}")
    println(f())
}
// CASE: only where it fits
fun text(f: () -> String) = f()
fun text1(f: (Int) -> String) = f(1)
val member = "property of the file"
val other = "property of the file"
open class B { private val hidden = "hidden"; fun use() = hidden }
fun hidden() = "function of the file"
class C : B() {
    val local = "property"
    fun member(x: Int) = "member $x"
    fun other(x: Int = 7) = "other $x"
    fun a(): String {
        fun local(x: Int) = "local $x"
        return text(::local) + ", " + text1(::local)
    }
    fun b() = text(::member) + ", " + text1(::member) + ", " + text(::other)
    fun c() = text(::hidden)
}
fun main() {
    val c = C()
    println("${c.a()}, ${c.b()}, ${c.c()}")
}
// CASE: of objects and receivers
fun text(f: () -> String) = f()
val one = "property of the file"
val two = "property of the file"
class Receiver { fun one() = "of the receiver"; val three = "property of the receiver" }
class C {
    fun one() = "of the class"
    fun three() = "of the class"
    companion object { fun two() = "of the companion"; val four = "property of the companion" }
    fun four() = "of the class"
    fun a() = text(::one) + ", " + text(::two) + ", " + text(::four)
    fun b() = with(Receiver()) { text(::one) + ", " + text(::three) + ", " + text(::two) }
    class N { fun a() = text(::two) + ", " + text(::one) + ", " + text(::four) }
}
fun Receiver.c() = text(::one) + ", " + text(::three)
fun main() {
    println(C().a())
    println(C().b())
    println(C.N().a())
    println(Receiver().c())
}
// CASE: with their own types
fun <R> run2(f: () -> R) = f()
fun <T> id(x: T) = x
val two = "property of the file"
val four = "property of the file"
fun five() = "function of the file"
class C {
    companion object { fun two() = 2; val five = 5; private val three = 3 }
    val local = "property"
    fun four() = 4
    fun a(): Int {
        fun local() = 1
        val sum: Int = run2(::local) + run2(::two) + run2(::four) + run2(::five) + run2(::three)
        return sum + listOf(::local, ::two, ::four).sumOf { it() } + id(::local)()
    }
    class N { fun a() = run2(::two) + run2(::five) }
}
object O {
    fun two() = 20
    fun a() = run2(::two) + 1
}
fun main() { println("${C().a()}, ${C.N().a()}, ${O.a()}") }
