import java.util.Arrays.*
class Test {
    fun encode() = toString(intArrayOf(42))
}
fun main(){ check(Test().encode() == "[42]") }
