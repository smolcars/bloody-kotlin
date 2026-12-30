// super.f() and super.p where f or p is an inline member, in the same module or in a library, also with super@Outer.
// FILE: lib/Base.kt
package lib
open class LibBase(val k: Int) {
    var lvBack: String = ""
    var lnBack: Int = 0
    inline fun lf(x: Int, f: (Int) -> Int): Int = f(k + x)
    inline fun <reified T> lrf(): String = "${T::class.simpleName}:$k"
    inline val lp: Int get() = k * 10
    inline val lCaller: String get() = Throwable().stackTrace[0].methodName
    inline var lv: String
        get() = "${Throwable().stackTrace[0].methodName}:$lvBack"
        set(v) { lvBack = "${Throwable().stackTrace[0].methodName}:$v" }
    inline var ln: Int
        get() = lnBack + if (Throwable().stackTrace[0].methodName == "g") 10 else 0
        set(v) { lnBack = v + if (Throwable().stackTrace[0].methodName == "g") 100 else 0 }
}
// FILE: Main.kt
import lib.*
open class A(val a: Int) {
    var svBack: String = ""
    var snBack: Int = 0
    inline fun f(x: Int, b: (Int) -> Int): Int = b(a + x)
    inline fun <reified T> rf(): String = "${T::class.simpleName}:$a"
    inline val p: Int get() = a + 100
    inline val sCaller: String get() = Throwable().stackTrace[0].methodName
    inline var sv: String
        get() = "${Throwable().stackTrace[0].methodName}:$svBack"
        set(v) { svBack = "${Throwable().stackTrace[0].methodName}:$v" }
    inline var sn: Int
        get() = snBack + if (Throwable().stackTrace[0].methodName == "g" || Throwable().stackTrace[0].methodName == "h") 10 else 0
        set(v) { snBack = v + if (Throwable().stackTrace[0].methodName == "g" || Throwable().stackTrace[0].methodName == "h") 100 else 0 }
}
open class B(a: Int) : A(a) {
    fun g(): String {
        super.sv = "x"
        val r = super.sv
        super.sn = 1
        super.sn++
        super.sn += 2
        return "${super.f(2) { it * 3 }},${super.rf<Int>()},${super.p},${super.sCaller},$r,${super.sn}"
    }
    inner class Inner {
        fun h(): String {
            super@B.sv = "y"
            val r = super@B.sv
            super@B.sn = 5
            super@B.sn += 3
            return "${super@B.f(5) { it + 1 }},${super@B.rf<String>()},${super@B.p},${super@B.sCaller},$r,${super@B.sn}"
        }
    }
}
class C(k: Int) : LibBase(k) {
    fun g(): String {
        super.lv = "z"
        val r = super.lv
        super.ln = 2
        super.ln++
        super.ln += 4
        return "${super.lf(3) { it * 2 }},${super.lrf<Long>()},${super.lp},${super.lCaller},$r,${super.ln}"
    }
}
fun main() {
    println(B(1).g())
    println(B(1).Inner().h())
    println(C(4).g())
}
