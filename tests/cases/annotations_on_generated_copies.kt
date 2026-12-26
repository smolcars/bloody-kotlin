// The static methods of a companion's members, the overloads of a constructor, bridges and DefaultImpls carry their member's annotations.
@Retention(AnnotationRetention.RUNTIME) annotation class A(val n: Int = 0)
class Cc { companion object { @JvmStatic @get:A(1) @set:A(2) @setparam:A(3) var v = 1; @JvmStatic @get:A(4) var w: Int get() = 1; @A(6) set(@A(7) v) {}; @JvmStatic @JvmOverloads @A(8) fun o(@A(9) a: Int = 1, @A(10) s: String = "") {}; @JvmStatic @Deprecated("x") val dp = 1; @JvmStatic @get:Deprecated("x") val dg = ""; @JvmStatic @get:A(3) lateinit var l: String; @JvmStatic private val pr = 1; @JvmStatic @set:A(3) var st: String = ""; @JvmStatic var pst: String = ""; private set; @JvmStatic @get:JvmSynthetic val sy = 1 } }
interface Cm { companion object { @JvmStatic @A(1) fun s() {}; @JvmStatic @get:A(2) val v get() = 1 } }
interface I { @A(1) fun f(@A(2) x: Int = 1, s: String): String? = ""; @get:A(3) val b: Int get() = 1; @A(4) val c: String get() = ""; @get:A(3) var d: Int get() = 1; @A(6) set(@A(7) v) {}; @Deprecated("x") fun dep() {}; suspend fun su(@A(1) x: Int) {}; @A(8) fun <T> @receiver:A(9) T.ex(@A(10) l: List<T>) {}; @JvmSynthetic fun jsy() {} }
class O1 @A(1) @JvmOverloads constructor(@A(2) val a: Int = 1, @A(3) val b: String = "") { @A(1) @JvmOverloads constructor(@A(2) a: Long, @A(3) b: String = "") : this(1) }
class O2 @A(1) constructor(val a: Int = 1)
open class Su { @A(1) open suspend fun su(@A(2) x: String) {}; @A(3) suspend fun fi(@A(4) x: String) {} }
sealed class Sl @A(1) constructor(@A(2) val a: Int, @A(3) val s: String?)
class Pc @A(1) private constructor(@A(2) val a: Int) { companion object { fun mk() = Pc(1) } ; class N { fun f() = Pc(2) } }
open class G<T> { @A(1) open fun g(@A(2) t: T) {}; open val p: Any @A(4) get() = 1; @set:A(3) open var q: T? = null }
class H : G<String>() { @A(5) override fun g(@A(6) t: String) {}; override val p: String @A(7) get() = ""; @set:A(8) override var q: String? = null }
fun main() {
    for (n in listOf("Cc", "Cc\$Companion", "Cm", "I", "I\$DefaultImpls", "O1", "O2", "Su", "Sl", "Pc", "G", "H")) {
        val c = Class.forName(n)
        println(n)
        for (m in (c.declaredMethods.toList<java.lang.reflect.Executable>() + c.declaredConstructors).filter { '$' !in it.name }.sortedBy { it.toString() })
            println("  $m ${m.annotations.toList()} ${m.parameterAnnotations.map { it.toList() }}")
    }
}
