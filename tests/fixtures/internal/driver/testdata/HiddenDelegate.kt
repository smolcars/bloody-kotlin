open class Base {
    private val label by lazy { "base" }
    private val length get() = label.length
    fun first() = label + length
}
class Child : Base() {
    private val label by lazy { "child" }
    private val length get() = label.length
    fun second() = label + length
}
fun main() {
    val x = Child()
    check(x.first() == "base4")
    check(x.second() == "child5")
}
