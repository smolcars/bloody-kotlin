interface X
interface Y
object Z : X, Y
fun X.d(): Int = 7
fun Y.d(): Long = 8
fun f(): String = "f"
@JvmName("a") fun <T : () -> Int> f4(x: T) { println("int4 " + x()) }
@JvmName("b") fun <T : () -> String> f4(x: T) { println("str4 " + x()) }
fun <T : () -> Int> f6(x: T) { println("int6 " + x()) }
fun <T : () -> Int> f8(x: List<T>) { println("int8 " + x[0]()) }
fun f7(x: () -> Int) { println("int7 " + x()) }
fun main() {
    f4(::f)
    f7(Z::d)
    f6(Z::d)
    f4(Z::d)
    f8(listOf(Z::d))
}
