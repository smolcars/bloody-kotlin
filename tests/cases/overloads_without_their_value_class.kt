import java.lang.reflect.Modifier
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import l.*

// An overload's own parameters decide whether its name has a hash: Java calls st("a").
@JvmInline value class V(val s: String)
object O {
    @JvmStatic @JvmOverloads fun st(a: String, t: Duration = 1.seconds, n: Int = 2): String = "$a$t$n"
    @JvmOverloads fun two(v: V, t: Int = 1, w: V = V("w")): String = "$v$t$w"
    @JvmOverloads fun ret(t: Duration = 1.seconds): V = V("$t")
    @JvmOverloads fun String.ext(v: V = V("d")): String = this + v
    @JvmOverloads @JvmName("named") fun nm(v: V = V("d")): String = "$v"
    @JvmOverloads fun nd(v: V? = V("x"), n: Int = 1, d: Duration? = null): String = "$v$n$d"
}
class C { companion object { @JvmStatic @JvmOverloads fun cs(a: String, t: Duration = 1.seconds): String = "$a$t" } }
@JvmOverloads fun top(a: String, t: Duration = 1.seconds): String = "$a$t"

fun main() {
    println(J.calls()); println(Lib.lib("k") + Lib.lib("k", 3.seconds))
    for (c in listOf("O", "C", "C\$Companion", "MainKt", "l.Lib")) for (m in Class.forName(c).declaredMethods.filter { "main" !in it.name && !it.isSynthetic }.map { "${it.name}(${it.parameterTypes.joinToString { it.simpleName }}) ${Modifier.toString(it.modifiers)}" }.sorted()) println("$c.$m")
}
// FILE: J.java
public class J { public static String calls() { return O.st("a") + O.INSTANCE.ext("b") + C.cs("c") + C.Companion.cs("d") + MainKt.top("e") + l.Lib.lib("f"); } }
// FILE: lib/L.kt
package l
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
object Lib { @JvmStatic @JvmOverloads fun lib(a: String, t: Duration = 1.seconds): String = "$a$t" }
