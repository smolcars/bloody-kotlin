@file:Suppress("NON_FINAL_MEMBER_IN_OBJECT")
import java.lang.reflect.Modifier
open class Host {
    companion object {
        @JvmStatic open fun a() {}
        @JvmStatic @JvmOverloads open fun b(x: Int = 1, y: Int = 2) {}
        @JvmStatic open val c = 1
        @JvmStatic open var d = 1
        @JvmStatic open var e: Int get() = 1; set(v) {}
        @JvmStatic protected open fun f() {}
        @JvmStatic protected open val g = 1
        @JvmStatic open fun h(vararg x: Int) {}
        @JvmStatic open suspend fun i() {}
        @get:JvmStatic open var j = 1
        @JvmStatic open val String.k get() = 1
        @JvmStatic val String.l get() = 1
        @JvmStatic val String.m @JvmSynthetic get() = 1
        @JvmStatic @get:JvmSynthetic val String.m2 get() = 1
        @JvmStatic val n @JvmSynthetic get() = 1
        @JvmStatic var o = 1
            @JvmSynthetic set
        @JvmStatic @Deprecated("", level = DeprecationLevel.HIDDEN) val r = 1
        @JvmStatic @Deprecated("", level = DeprecationLevel.HIDDEN) var String.s get() = 1; set(v) {}
        @JvmStatic @Deprecated("", level = DeprecationLevel.HIDDEN) fun t() {}
        @JvmStatic @get:JvmSynthetic val nul: String? = null
        @JvmStatic @get:JvmSynthetic @set:JvmSynthetic var lst: List<String> = listOf()
        @JvmStatic @get:JvmSynthetic @get:Synchronized val sy = 1
        @JvmStatic var u by lazy2()
        @JvmStatic @JvmSynthetic protected fun x() {}
        @JvmStatic @JvmSynthetic @JvmOverloads fun y(a: Int = 1) {}
        @JvmStatic open external fun z()
        @JvmStatic final fun fin() {}
    }
}
class D(var v: Int) { operator fun getValue(a: Any?, b: Any?) = v; operator fun setValue(a: Any?, b: Any?, c: Int) { v = c } }
fun lazy2() = D(1)
object O {
    @JvmStatic open fun a() {}
    @JvmStatic open val c = 1
    @JvmStatic open var e: Int get() = 1; set(v) {}
    @JvmStatic @JvmOverloads open fun b(x: Int = 1, y: Int = 2) {}
}
interface I { companion object {
    @JvmStatic open fun a() {}
    @JvmStatic open val c = 1
    @JvmStatic @JvmOverloads open fun b(x: Int = 1, y: Int = 2) {}
} }
annotation class Mark(val s: String)
open class Marked {
    companion object {
        @JvmStatic @get:Mark("a") val a = 1
        @JvmStatic val b @Mark("b") get() = 1
        @JvmStatic @set:Mark("c") @setparam:Mark("p") var c = ""
        @JvmStatic @Deprecated("x") val d = ""
        @JvmStatic @get:Deprecated("x") val e = ""
        @JvmStatic @get:Mark("f") val String.f get() = 1
        @JvmStatic var g = 1
            @Mark("set") set(@Mark("v") v) { field = v }
        @get:JvmStatic val h = 1
        @JvmStatic @get:Mark("i") @get:JvmName("iii") val i by lazy { 1 }
        @JvmStatic @Mark("j") fun j() {}
        @JvmStatic @get:Mark("i") var String.k get() = 1
            @Mark("ks") set(@Mark("kv") v) {}
    }
}
object MarkedObject { @JvmStatic @get:Mark("a") val a = 1 }

fun describe(c: Class<*>) {
    println(c.name)
    for (m in c.declaredMethods.filter { "lambda" !in it.name }.sortedBy { it.name + it.parameterCount })
        println("  ${m.toGenericString()} synthetic=${m.isSynthetic} ${m.annotations.toList()} ${m.parameterAnnotations.map { it.toList() }}")
}

fun main() {
    for (c in listOf(Host::class.java, Host.Companion::class.java, O::class.java, I::class.java, I.Companion::class.java,
        Marked::class.java, Marked.Companion::class.java, MarkedObject::class.java)) describe(c)
}
