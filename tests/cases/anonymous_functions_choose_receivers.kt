class A(val v: Int) {
    fun a() = run(fun() = v)
    fun b() = run(fun(): Int = v)
    fun c() = run(fun(x): Int = x.v)
    fun d() = run(fun(x: A) = x.v)
    fun e() = with(this, fun(x): Int = x.v)
    fun f() = with(this, fun(x: A): Int { return x.v })
    fun g() = with(this, fun A.() = v)
    fun h() = apply(fun(x) { println(x.v) }).v
    fun i() = run(fun A.() = v)
}
fun <T> over(f: () -> T): String = "plain ${f()}"
fun <T> over(f: String.() -> T): String = "receiver ${"s".f()}"
fun <T> two(f: Int.() -> T): String = "receiver ${1.f()}"
fun <T> two(f: (Int, Int) -> T): String = "two ${f(1, 2)}"
fun main() {
    val a = A(3)
    println("${a.a()} ${a.b()} ${a.c()} ${a.d()} ${a.e()} ${a.f()} ${a.g()} ${a.h()} ${a.i()}")
    println(over(fun() = 1))
    println(over(fun(x: String) = x.length))
    println(over(fun String.() = length))
    println(two(fun(x: Int) = x))
    println(two(fun(x: Int, y: Int) = x + y))
}
