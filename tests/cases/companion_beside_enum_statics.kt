enum class T(val v: Int) {
    A(1), B(2);
    fun byNumber() = valueOf(v)
    fun byName() = valueOf(name)
    companion object {
        fun valueOf(v: Int): T? = entries.find { it.v == v }
        fun values(x: Int) = x
        fun number() = valueOf(1)
        fun name() = valueOf("B")
    }
}
class C(val s: String) {
    class N(val v: String)
    companion object { fun N(c: Int) = N("companion $c") }
}
fun main() {
    println(T.valueOf(2)); println(T.valueOf("A")); println(T.valueOf(v = 1)); println(T.valueOf(value = "B"))
    println(T.values(3)); println(T.values().size)
    println(T.A.byNumber()); println(T.A.byName()); println(T.number()); println(T.name())
    println(C.N(3).v); println(C.N("s").v)
}
