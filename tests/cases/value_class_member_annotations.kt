import l.*

// Annotations of a value class's members, on the static methods and those with the interface's name.
interface S { @get:A(1) val g: Int; @get:A(3) @set:A(4) @setparam:A(5) var h: Int; @A(7) fun @receiver:A(8) String.e(@A(9) x: Int); @get:A(2) val @receiver:A(6) String.ex: Int; fun plain(s: String): String; @Throws(java.io.IOException::class) fun th()
 @A(9) fun sd(@A(8) x: String): String = x
 var String.st: Int get() = 1; @A(3) set(@A(4) v) {}
 suspend fun su(@A(1) x: String): String? }
class SI : S, K { override val g = 1; override var h = 2; override fun String.e(x: Int) {}; override val String.ex get() = 1; override fun plain(s: String) = s; override fun th() {}; override fun kb(x: String) = x; override val kg = 1; override suspend fun su(x: String): String? = x }
@JvmInline value class VS(val s: S) : S by s
@JvmInline value class VK(val s: K) : K by s
@JvmInline value class VN(val i: Int) : S, K { override val g get() = 1; @get:A(2) override var h: Int get() = 2; @A(1) set(@A(2) v) {}; override fun String.e(x: Int) {}; override val String.ex get() = 1; @A(3) override fun plain(@A(4) s: String) = s; @Deprecated("x") override fun th() {}; override fun kb(x: String) = x; override val kg get() = 1; @A(1) override suspend fun su(@A(2) x: String): String? = x }
@JvmInline value class VO(val i: Int) { @get:A(1) var @receiver:A(6) String.ex: Int get() = 1; @A(3) set(@A(4) v) {}; @setparam:A(2) @set:A(8) var p: Int get() = 1; set(v) {}; @A(3) fun @receiver:A(4) Int.f(@A(6) z: Int) {}; @A(1) val pr: Int get() = 1; @Deprecated("x") val dp: Int get() = 1; @Deprecated("x") fun df() {}; @JvmSynthetic fun js(s: String) = s; @get:JvmSynthetic val jp: String get() = ""; @A suspend fun su(@A x: String) = x }
class P(s: S, k: K) : S by s, K by k
fun show(c: Class<*>) {
    for (m in c.declaredMethods.sortedBy { it.toString() }) println("${m.name} ${m.annotations.toList()} ${m.parameters.map { it.annotations.toList() }} ${java.lang.reflect.Modifier.toString(m.modifiers)} ${m.isSynthetic} ${m.exceptionTypes.toList()}")
    for (m in c.declaredConstructors) println("$m ${m.annotations.toList()} ${m.parameterAnnotations.map { it.toList() }}")
}
fun main() { for (c in listOf(VS::class, VK::class, VN::class, VO::class, P::class)) { println(c.simpleName); show(c.java) } }
// FILE: lib/L.kt
package l
annotation class A(val n: Int = 0)
interface K { @A(1) fun kb(@A(2) x: String): String; @get:A(3) val kg: Int; @A(4) fun kd(@A(5) x: String): String? = x }
