// The annotations of a value class's property go to its field and accessors, and to
// the static methods that its other accessors become. Those of an overriding function
// and of its parameters go to its instance method too.
annotation class A(val s: String)
interface I { val b: String; var w: Int }
@JvmInline value class V(@field:JvmSynthetic @get:JvmSynthetic val a: Int): I {
    @get:JvmSynthetic override val b: String get() = "B"
    @get:JvmSynthetic val c: List<String> get() = listOf()
    @get:Throws(Exception::class) @get:A("d") val d: Int get() = 1
    val e: Int @JvmSynthetic @A("e") get() = 2
    @get:A("w") @set:A("sw") @setparam:A("p") @set:JvmSynthetic override var w: Int get() = 1; set(x) {}
}
@JvmInline value class U(@field:A("f") @get:A("g") @get:Throws(java.io.IOException::class) @get:Strictfp val a: List<String>)
@JvmInline value class T(@field:A("f") @get:A("g") private val a: String)
@JvmInline value class S(@get:Deprecated("y") val a: String?)
interface N { val a: String? }
@JvmInline value class M(@get:JvmSynthetic override val a: String) : N
interface F { fun getF(x: Int): Int; var p: Int; fun String.getG(x: Int): Int; var String.q: Int; context(c: String) var Int.r: Long }
@JvmInline value class O(@all:JvmSynthetic val a: Int) : F {
    @A("fun") @Throws(Exception::class) override fun getF(@P x: Int) = x
    override fun @receiver:P String.getG(x: Int) = x
    override var @receiver:P String.q: Int get() = 1; set(@P v) {}
    context(c: String) @setparam:P override var @receiver:P Int.r: Long get() = 1; set(v) {}
    override var p: Int @A("get") get() = 1; @A("set") set(@P v) {}
}
class All { @all:JvmSynthetic @all:A("all") @all:Throws(Exception::class) val getA: List<String> = listOf() }
fun main() {
    for (k in listOf(V::class, U::class, T::class, S::class, M::class, C::class, X::class, O::class, All::class)) {
        println(k.java.name)
        for (m in k.java.declaredMethods.filter { it.name.contains("get") || it.name.contains("set") }.sortedBy { it.name + it.returnType }) println("  ${m.modifiers} ${m.toGenericString()} ${m.annotations.toList()} ${m.parameterAnnotations.map { it.toList() }}")
        for (f in k.java.declaredFields) println("  ${f.modifiers} ${f.toGenericString()} ${f.annotations.toList()}")
    }
}
@Target(AnnotationTarget.VALUE_PARAMETER) annotation class P
class C { companion object { @get:A("x") @get:Throws(Exception::class) @JvmStatic val @receiver:P Int.z: Int get() = 1 } }
@JvmInline value class X(val a: Int) { @get:A("x") val @receiver:P Int.z: Int get() = 1 }
