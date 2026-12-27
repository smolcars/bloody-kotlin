// MESSAGES: -Wextra
// Many checks report from one walk over the code. These are the messages of several of them on one line.
package many

open class Base { open fun f(): Int = 0; protected open val p: Int = 1 }

fun nothing() {}

fun local(s: String, xs: List<Int>) {
    fun one(): Int = return 1; ; fun two(): Int = return s!!.length; ; val o = object : Base() { public override fun f(): Int = return 1 }
    val _ = nothing(); for (_ in listOf(Unit)) { nothing() }; when (val _ = nothing()) { else -> {} }
    class Local(public val a: Int, open val b: Int) { public final fun g(): Int = return a; public constructor() : this(1, 2) }; println(Local().g() + Local().b)
    println(xs.map { x -> 1 }.map { y -> xs.map { z -> y } }); println(one() + two() + o.f())
    println(run { val _ = nothing(); fun three(): Int = return 3; ; object { public fun h(): Int = return three() }.h() })
    val anonymous = fun(vararg z: Int): Int = return z.size; println(anonymous); println("$s")
}

public final class Top(public final val a: Int = run { fun d(): Int = return 1; ; d() }) { public final fun f(): Int = return 1; public open val g: Int get() = return 2 }
public object Single { public open fun f(): Unit {}; internal class In { public final val x: Int = 1 } }
public interface I { public abstract val x: Int; open fun f(); public open fun g() { val _ = nothing() } }
sealed abstract class S protected constructor() { public class T : S() { public final override fun toString(): String = return "" } }
enum class E private constructor(public val a: Int) { A(run { fun e(): Int = return 1; ; e() }) { public override fun f(): Int = return 1 }; open fun f(): Int = return 2 }
var top: Int = run { fun i(): Int = return 1; ; i() }; public get; public set(x: Int) { field = x }
