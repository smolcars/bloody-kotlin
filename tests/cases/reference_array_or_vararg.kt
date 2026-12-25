class B {
    fun h(vararg e: String) = "vararg" + e.size
    @JvmName("array") fun h(e: Array<String>) = "array" + e.size
    fun g(vararg e: String, n: Int = 0) = "vararg" + e.size + n
    @JvmName("array") fun g(e: Array<String>, n: Int) = "array" + n
}
fun p(vararg e: Int) = "vararg" + e.size
@JvmName("array") fun p(e: IntArray) = "array" + e.size
fun q(vararg e: Any) = "vararg" + e.size
fun q(e: Array<String>) = "array" + e.size
// Less specific than the vararg, so the vararg takes the array.
fun r(vararg e: String) = "vararg" + e.size
fun r(e: Any) = "any"
fun s(vararg e: String) = "vararg" + e.size
@JvmName("array") fun s(e: Array<out Any>) = "array" + e.size
fun t(vararg e: String) = "vararg" + e.size
@JvmName("array") fun t(e: Array<out String>?) = "array" + e!!.size
fun main() {
    val a = arrayOf("a", "b")
    val bound: (Array<String>) -> String = B()::h
    val unbound: (B, Array<String>) -> String = B::h
    val more: (Array<String>, Int) -> String = B()::g
    val ints: (IntArray) -> String = ::p
    println(bound(a) + unbound(B(), a) + more(a, 4) + ints(intArrayOf(1)))
    println(a.let(::q) + a.let(::r) + a.let(::s) + a.let(::t))
}
