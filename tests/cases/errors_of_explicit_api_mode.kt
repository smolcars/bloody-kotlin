public interface I {
    public fun i(): Int
}
fun f() = 1
public class C(val p: Int) : I {
    override fun i() = 1
    val x = 2
    private val y = 3
    public constructor() : this(0)
}
public data class D(val d: Int)
internal class E {
    fun e() = 1
}
public fun g() {
    class L {
        fun l() = 1
    }
}
// CASE: off
// NAMES:
// CASE: strict
// NAMES: -Xexplicit-api=strict
// OTHER COLUMNS: Main.kt:5:20
// CASE: warning
// NAMES: -Xexplicit-api=warning
// OTHER COLUMNS: Main.kt:5:20
// CASE: return types only
// NAMES: -XXexplicit-return-types=strict
