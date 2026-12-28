annotation class A(val s: String)

@A($"x")
class C {
    open fun f() {}
}
fun g(x: Int) {
    $"$${}"
    $"kept"
    $$$"$${}"
    $$$"kept"
    val unused = 1
    @Suppress("REDUNDANT_INTERPOLATION_PREFIX") $"s"
    val y = x!!
}
@Suppress("warnings")
fun h() { $"$${}" }
fun <T : Int> k() { println($"a" + ) }
