// The literals that an if, a when, a try or an elvis gives choose an overload
// as one literal does.
fun f(x: Long) = "Long"
fun f(x: Any) = "Any"
fun g(x: Long) = "Long"
fun g(x: Number) = "Number"
fun h(x: Int) = "Int"
fun h(x: Long) = "Long"
fun i(x: Byte) = "Byte"
fun i(x: Any) = "Any"
fun j(x: Long?) = "Long?"
fun j(x: Any?) = "Any?"
fun k(x: Long, y: String) = "Long String"
fun k(x: Any, y: Any) = "Any Any"
fun l(x: ULong) = "ULong"
fun l(x: Any) = "Any"
fun <T> m(x: T, y: Long) = "T Long"
fun <T> m(x: T, y: Any) = "T Any"
fun n(vararg x: Long) = "Longs"
fun n(vararg x: Any) = "Anys"
fun kind(x: Any?) = x?.javaClass?.simpleName
fun o(x: Long) = kind(x)
fun o(x: Any) = "Any"

class C(val s: String) {
    constructor(x: Long) : this("Long")
    constructor(x: Any, y: Int = 0) : this("Any")
    operator fun plus(x: Long) = "Long"
    operator fun plus(x: Any) = "Any"
    operator fun get(x: Long) = "Long"
    operator fun get(x: Any) = "Any"
}

fun main() {
    val c = System.nanoTime() != 0L
    println(f(if (c) 1 else 2) + " " + f(when { c -> 1; else -> 2 }) + " " + f(try { 1 } catch (e: Exception) { 2 }) + " " + f(if (c) (if (c) -1 else 3) else 2 * 3) + " " + f(null ?: 1))
    println(g(if (c) 1 else 2) + " " + h(if (c) 1 else 2) + " " + i(if (c) 1 else 2) + " " + i(if (c) 1 else 300) + " " + j(if (c) 1 else null) + " " + l(if (c) 1u else 2u))
    println(k(if (c) 1 else 2, "") + " " + k(if (c) 1 else 2, 1) + " " + m("", if (c) 1 else 2) + " " + n(1, if (c) 1 else 2) + " " + o(if (c) 1 else 2))
    println(C(if (c) 1 else 2).s + " " + (C("") + if (c) 1 else 2) + " " + C("")[if (c) 1 else 2])
    // Not beside a value of another type.
    val int = 7
    println(f(if (c) 1 else int) + " " + f(if (c) 1 else "") + " " + f(if (c) 1 else 2L) + " " + f(if (c) 1.toInt() else 2))
}
