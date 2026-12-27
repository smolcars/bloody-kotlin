// PLUGIN: compose
import androidx.compose.runtime.Composable

// What only compilers see: nullability and @Deprecated on the copies of a declaration, and none on what Java can't call.
interface G<T> { val x: T; fun T.g(): T = this; context(c: T) fun f(x: T): T = x; suspend fun su(t: T, n: String?): T = t }
class Ctor(@get:Deprecated("old") override val x: String) : G<Any>
interface Def<T> { @Deprecated("old") val d: T? get() = null; @Deprecated("old") var n: Int get() = 1; set(x) {} }
class Bare(@Deprecated("old") override val x: String) : G<Any>
class Defs : Def<String>, G<String> { @Deprecated("old") override val x: String = "a" }
@JvmInline value class DefV(val s: String) : Def<String>
interface Held<T> { val x: T }
@JvmInline value class BareV(val s: String) : Held<String> { @Deprecated("old") override val x: String get() = s }
@JvmInline value class ByV(val by: Defs) : Def<String> by by
abstract class Contexts : G<String>
interface Syn { @JvmSynthetic fun f(x: String): String = x; @get:JvmSynthetic val p: String get() = "" }
class SynC : Syn
interface Ui<T> { @get:Composable val c: T }
class UiC : Ui<String> { @get:Composable override val c: String get() = "a" }

// What javap says of each member, in alphabetical order.
fun members(c: Class<*>): List<List<String>> {
    val file = java.io.File.createTempFile("case", ".class")
    file.writeBytes(c.getResourceAsStream(c.name + ".class")!!.readBytes())
    val out = java.io.StringWriter()
    java.util.spi.ToolProvider.findFirst("javap").get().run(java.io.PrintWriter(out), java.io.PrintWriter(out), "-v", "-p", file.path)
    file.delete()
    val all = mutableListOf<MutableList<String>>()
    for (l in out.toString().lines()) {
        if (Regex("  \\S.*\\);").matches(l)) all.add(mutableListOf(l))
        else if (Regex("    Deprecated: true|      parameter \\d+:|\\s+\\S*\\.(NotNull|Nullable|Composable|Deprecated)\\(?").matches(l)) all.lastOrNull()?.add(l.trim())
    }
    return all.sortedBy { it[0] }
}

fun main() {
    for (c in listOf(Ctor::class, Bare::class, Defs::class, DefV::class, BareV::class, ByV::class, Contexts::class, SynC::class)) members(c.java).forEach(::println)
    members(UiC::class.java).forEach { println(it[0] + it.filter { it.endsWith("Composable") }) }
}
