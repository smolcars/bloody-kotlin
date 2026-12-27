// MESSAGES: -language-version 2.4
class A(val n: Int?) {
    fun inLambda() = run { if (n == null) return "none"; "some" }
    fun inVariable() = if (n != null) { val x = n.takeIf { it > 1 } ?: return "small"; "big $x" } else "none"
    fun written(): Int = n ?: return 0
    fun each(xs: List<Int>) = xs.forEach { if (it == n) return; println(it) }
}
