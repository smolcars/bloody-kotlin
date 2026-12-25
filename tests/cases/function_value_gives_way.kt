class S(val s: String)
fun <T> Array<T>.update(f: (T) -> T) { this[0] = f(this[0]) }
fun Int.show(s: String) = "ext $s"
fun Int.count(a: Int, b: Int) = a + b
fun <T> List<T>.pick(n: Int) = this[n]
class P(val update: S.(String) -> S) {
    val arr = arrayOf(1)
    fun go(): Int { arr.update { it + 5 }; return arr[0] }
    fun safe(a: Array<Int>?): Int? { a?.update { it + 7 }; return a?.get(0) }
}
fun args(show: Int.(Int) -> String, count: Int.(Int) -> Int) {
    println(5.show("x") + 5.show(1))
    println(5.count(1, 2) + 5.count(1))
}
fun safe(a: Array<Int>?, update: S.(String) -> S): Int? { a?.update { it + 9 }; return a?.get(0) }
fun gen(pick: Map<String, Int>.(Int) -> Int) = listOf("a", "b").pick(1) + mapOf("k" to 1).pick(4)
fun Int.of(x: Any) = "ext $x"
fun numbers(of: Int.(Long) -> String) = 0.of(1) + " " + 0.of(60 * 1000) + " " + 0.of("s")
fun small(of: Int.(Byte) -> String) = 0.of(1) + " " + 0.of(1000)
fun starred(of: Function2<Int, *, String>) = 0.of(1)
fun main() {
    println(numbers { "long $it" }); println(small { "byte $it" }); println(starred { _, x: Int -> "value $x" })
    val p = P { S(it) }
    println(p.go()); println(p.safe(arrayOf(1)))
    args({ "val $it" }, { it * 10 })
    println(safe(arrayOf(2)) { S(it) })
    println(gen { it + size })
}
