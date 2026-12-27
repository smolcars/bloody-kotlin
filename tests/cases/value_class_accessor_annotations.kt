// The annotations of a value class's property go to its field and accessors, and to
// the static methods that its other accessors become.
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
fun main() {
    for (k in listOf(V::class, U::class, T::class, S::class, M::class, C::class, X::class)) {
        println(k.java.name)
        for (m in k.java.declaredMethods.filter { it.name.contains("get") || it.name.contains("set") }.sortedBy { it.name + it.returnType }) println("  ${m.modifiers} ${m.toGenericString()} ${m.annotations.toList()} ${m.parameterAnnotations.map { it.toList() }}")
        for (f in k.java.declaredFields) println("  ${f.modifiers} ${f.toGenericString()} ${f.annotations.toList()}")
    }
}
@Target(AnnotationTarget.VALUE_PARAMETER) annotation class P
class C { companion object { @get:A("x") @get:Throws(Exception::class) @JvmStatic val @receiver:P Int.z: Int get() = 1 } }
@JvmInline value class X(val a: Int) { @get:A("x") val @receiver:P Int.z: Int get() = 1 }
