// The entries of an enum by other names: imported, renamed, of a typealias, of Java, inside the enum and its companion, and of two enums that share names.
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeUnit.*
import kotlin.annotation.AnnotationRetention.SOURCE as S
import java.lang.annotation.RetentionPolicy as RP
enum class E { X, Y; fun s() = when (this) { X -> 1; Y -> 2 }; companion object { fun t(e: E) = when (e) { X -> 1; Y -> 2 } } }
typealias EA = E
interface I { enum class G : I { A, B { override fun toString() = "b" } } }
fun a(e: TimeUnit) = when (e) { NANOSECONDS -> 1; MICROSECONDS -> 2; MILLISECONDS -> 3; TimeUnit.SECONDS -> 4; MINUTES -> 5; HOURS -> 6; DAYS -> 7 }
fun b(e: AnnotationRetention) = when (e) { S -> 1; AnnotationRetention.BINARY -> 2; AnnotationRetention.RUNTIME -> 3 }
fun c(e: EA) = when (e) { EA.X -> 1; (EA.Y) -> 2 }
fun d(e: RP) = when (e) { RP.SOURCE -> 1; RP.CLASS -> 2; java.lang.annotation.RetentionPolicy.RUNTIME -> 3 }
fun f(e: I) = when (e) { I.G.A -> 1; is I.G -> when (e) { I.G.B -> 2 }; else -> 3 }
fun <T : E> g(e: T) = when (e) { E.X -> 1; E.Y -> 2; else -> 3 }
fun h(e: E?) = when (e) { E.X -> 1; E.Y -> 2; null -> 3 }
fun j(e: E?): Int { if (e == E.X || e == null) return 0; return when (e) { E.Y -> 2 } }
fun k(e: DeprecationLevel): Int = when (e) { kotlin.DeprecationLevel.WARNING -> 1; DeprecationLevel.ERROR -> 2; DeprecationLevel.HIDDEN -> 3 }
fun l(e: E) { val x = e; when (x) { E.X -> print(1); E.Y -> print(2) } }
interface J
enum class E1 : J { X, Y }
enum class E2 : J { X, Y }
fun f4(x: J): Int = when (x) { E1.X, E2.Y -> 0; is E2 -> when (x) { E2.X -> 1 }; is E1 -> when (x) { E1.Y -> 1 }; else -> 2 }
fun f5(x: J): Int = when (x) { E2.X -> 0; is E2 -> when (x) { E2.Y -> 1 }; else -> 2 }
fun main() {
    println(listOf(f4(E1.X), f4(E2.X), f4(E1.Y), f5(E2.X), f5(E2.Y), f5(E1.Y)))
    println(a(DAYS)); println(b(S)); println(c(E.Y)); println(d(RP.CLASS)); println(f(I.G.B)); println(g(E.X)); println(h(null)); println(j(E.Y)); println(k(DeprecationLevel.ERROR)); println(E.X.s()); println(E.t(E.Y)); l(E.X)
}
