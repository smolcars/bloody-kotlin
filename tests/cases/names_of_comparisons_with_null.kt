// What a `when` says of a subject that is known to be null, or that has a branch for null.
// CASE: a comparison of null
// NAMES:
enum class E { X, Y }
object C
fun a1(x: Any?): Int = when (x) { null -> when (x) { false -> 1; else -> 2 }; else -> 7 }
fun a2(x: Any?): Int { if (x == null) return when (x) { false -> 1; else -> 2 }; return 3 }
fun a3(x: Any?): Int { if (x == null) return when (x) { false -> 1; true -> 3; else -> 2 }; return 3 }
fun a4(x: Any?): Int { if (x == null) return when (x) { "a" -> 1; 5 -> 3; E.X -> 4; C -> 5; null -> 6; else -> 2 }; return 3 }
fun a5(x: Boolean?): Int { if (x == null) return when (x) { false -> 1; true -> 3; else -> 2 }; return 3 }
fun a6(x: Boolean?): Int = when (x) { null -> when (x) { false -> 1; else -> 2 }; else -> 7 }
fun a7(x: E?): Int = when (x) { null -> when (x) { E.X -> 1; else -> 2 }; else -> 7 }
fun a8(x: String?): Int = when (x) { null -> when (x) { "" -> 1; else -> 2 }; else -> 7 }
fun a9(x: Any?): Int { if (x == null) { if (x == false) return 1; if (x == "") return 2 }; return 3 }
fun a11(x: Any?): Int { return when (x) { null -> when (x) { false -> 1; null -> 2 }; else -> 7 } }
fun a12(x: Any?, y: Any?): Int { if (x == null) return when (x) { y -> 1; else -> 2 }; return 3 }
fun a13(x: Any?, y: Any): Int { if (x == null) return when (x) { y -> 1; else -> 2 }; return 3 }
fun a14(x: Any?): Int { if (x == null) return when (x) { false, true -> 1; else -> 2 }; return 3 }
fun a15(x: Any?): Int { if (x == null) return when (val y = x) { false -> 1; else -> 2 }; return 3 }
fun main() {}
// CASE: an else after null
// NAMES:
object C
fun a1(x: Any?): Int { if (x == null) return when (x) { null -> 6; else -> 2 }; return 3 }
fun a2(x: Any?): Int { if (x == null) return when (x) { "a" -> 1; else -> 2 }; return 3 }
fun a3(x: String?): Int = when (x) { null -> when (x) { null -> 1; else -> 2 }; else -> 3 }
fun a4(x: Any?): Int { if (x == null) return when (x) { is Int -> 1; null -> 6; else -> 2 }; return 3 }
fun a5(x: Any?): Int { if (x == null) return when (x) { is Int? -> 1; else -> 2 }; return 3 }
fun a6(x: Any?): Int { if (x == null) return when (x) { !is Int -> 1; else -> 2 }; return 3 }
fun a7(x: Nothing?): Int = when (x) { null -> 1; else -> 2 }
fun a8(x: Boolean?): Int { if (x == null) return when (x) { null -> 6; else -> 2 }; return 3 }
fun a9(x: Boolean?): Int { if (x == null) return when (x) { null -> 6; true -> 1; else -> 2 }; return 3 }
fun <T> a10(x: T): Int { if (x == null) return when (x) { null -> 6; else -> 2 }; return 3 }
fun a11(x: Any?): Int = when (x) { is Any -> 1; null -> 2; else -> 3 }
fun a12(x: Any?): Int { if (x == null) return when (x) { null, 1 -> 6; else -> 2 }; return 3 }
fun a13(x: Any?): Int { if (x == null) return when (x) { null -> 6; 2 -> 5; else -> 2 }; return 3 }
fun a14(x: Any?, c: Boolean): Int { if (x == null) return when (x) { null if c -> 6; else -> 2 }; return 3 }
fun main() {}
// CASE: an else after null and the type itself
// NAMES:
interface I
fun a1(x: String?): Int = when (x) { null -> 1; is String -> 2; else -> 3 }
fun a2(x: List<Int>?): Int = when (x) { is List<Int> -> 1; null -> 2; else -> 3 }
fun a3(x: I?): Int = when (x) { null, is I -> 2; else -> 3 }
fun a4(x: I?): Int = when (x) { null, is Any -> 2; else -> 3 }
fun <T : I?> a5(x: T): Int = when (x) { null -> 1; is I -> 2; else -> 3 }
fun <T> a6(x: T): Int = when (x) { null -> 1; is Any -> 2; else -> 3 }
fun a7(x: Int?): Int = when (x) { null -> 1; is Int -> 2; else -> 3 }
fun a8(x: Int?): Int = when (x) { null -> 1; is Number -> 2; else -> 3 }
fun a9(x: I?): Int { when (x) { null -> return 1; is I -> return 2; else -> return 3 } }
fun a10(x: I?): Int = when (x) { null -> 1; is I -> 2 }
fun main() {}
// CASE: a type parameter that is null, and Unit
// NAMES:
object C
fun a1(u: Unit?): Int = when (u) { null -> 1; Unit -> 2; else -> 3 }
fun a2(u: Unit?): Int = when (u) { null -> 1; is Unit -> 2; else -> 3 }
fun a3(u: C?): Int = when (u) { null -> 1; C -> 2; else -> 3 }
fun a4(u: Unit): Int = when (u) { Unit -> 2; else -> 3 }
fun <T> a5(x: T): Int { if (x == null) return when (x) { "a" -> 6; else -> 2 }; return 3 }
fun <T> a6(x: T): Int { if (x == null) { if (x == null) return 1; if (x != null) return 2 }; return 3 }
fun <T : Any> a7(x: T?): Int { if (x == null) return when (x) { null -> 6; else -> 2 }; return 3 }
fun <T : Any> a8(x: T?): Int { if (x == null) return when (x) { "a" -> 6; else -> 2 }; return 3 }
fun <T : Any> a9(x: T?): Int { if (x == null) { if (x == null) return 1; if (x != null) return 2 }; return 3 }
fun <T : String?> a10(x: T): Int { if (x == null) return when (x) { null -> 6; else -> 2 }; return 3 }
fun <T> a11(x: T): Int = when (x) { null -> when (x) { null -> 6; else -> 2 }; else -> 3 }
fun <T> a12(x: T): Int { if (x == null) return when (val y = x) { null -> 6; else -> 2 }; return 3 }
class B<T>(val x: T) { fun a13(): Int { if (x == null) return when (x) { null -> 6; "" -> 1; else -> 2 }; return 3 } }
fun <T> a14(x: T): Int = when (x) { is Any -> 1; null -> 2; "" -> 3; else -> 3 }
fun main() {}
// CASE: an object, and else
// NAMES:
import kotlin.coroutines.EmptyCoroutineContext
interface I
object C : I
data object D : I
object Q : I { override fun equals(other: Any?) = true }
class K { companion object; object N }
open class O; object P : O()
fun a1(u: C?): Int = when (u) { null -> 1; C -> 2; else -> 3 }
fun a2(u: C): Int = when (u) { C -> 2; else -> 3 }
fun a3(u: D): Int = when (u) { D -> 2; else -> 3 }
fun a4(u: Q): Int = when (u) { Q -> 2; else -> 3 }
fun a5(u: K.Companion): Int = when (u) { K -> 2; else -> 3 }
fun a7(u: K.N?): Int = when (u) { K.N -> 2; null -> 4; else -> 3 }
fun a8(u: EmptyCoroutineContext): Int = when (u) { EmptyCoroutineContext -> 2; else -> 3 }
fun a9(u: I): Int = when (u) { C -> 2; else -> 3 }
fun a10(u: I): Int { if (u is C) return when (u) { C -> 2; else -> 3 }; return 1 }
fun a12(u: O): Int = when (u) { P -> 2; else -> 3 }
fun a13(u: C?): Int = when (u) { C -> 2; else -> 3 }
fun <T : C> a14(u: T): Int = when (u) { C -> 2; else -> 3 }
fun a15(u: C): Int { val c = C; return when (u) { c -> 2; else -> 3 } }
fun a16(u: C): Int = when { u == C -> 2; else -> 3 }
fun a17(u: C): Int = when (u) { C, C -> 2; else -> 3 }
fun a18(u: C?): Int { if (u == null) return 1; return when (u) { C -> 2; else -> 3 } }
fun main() {}
// CASE: generic properties that are null
// NAMES:
class B<T>(val v: T) { val w: T = v; fun m(o: B<T>): Int { if (o.v == null) { if (o.v == null) return 1 }; return 0 }
  fun n(): Int { if (w == null) { if (w == null) return 1; if (w != null) return 2 }; return 0 }
  fun n2(): Int { if (this.w == null) { if (this.w == null) return 1; if (w == null) return 2 }; return 0 } }
class C<T : Any>(val v: T?) { fun n(): Int { if (v == null) { if (v == null) return 1 }; return 0 } }
fun <T> f(b: B<T>): Int { if (b.v == null) { if (b.v == null) return 1 }; return 0 }
fun <T> f2(b: B<T>): Int { if (b.v == null) { if (b.v != null) return 1 }; return 0 }
fun f3(b: B<String?>): Int { if (b.v == null) { if (b.v == null) return 1 }; return 0 }
fun <T> f4(b: B<T>): Int { if (b.v == null) return when (b.v) { null -> 1; "a" -> 2; else -> 3 }; return 0 }
fun <T : Any> f5(b: B<T?>): Int { if (b.v == null) { if (b.v == null) return 1 }; return 0 }
fun <T : Any> f6(b: B<T>): Int { if (b.v == null) { if (b.v == null) return 1 }; return 0 }
fun <T> f7(b: B<B<T>>): Int { if (b.v.v == null) { if (b.v.v == null) return 1 }; return 0 }
fun f8(b: B<*>): Int { if (b.v == null) { if (b.v == null) return 1 }; return 0 }
fun <T> f9(b: B<T>): Int { if (b.w == null) return when (b.w) { null -> 1; else -> 3 }; return 0 }
fun f10(b: B<String?>): Int { if (b.v == null) return when (b.v) { null -> 1; "a" -> 2; else -> 3 }; return 0 }
fun <T> f11(b: Pair<T, T>): Int { if (b.first == null) { if (b.first == null) return 1 }; return 0 }
fun <T : String?> f12(b: B<T>): Int { if (b.v == null) { if (b.v == null) return 1 }; return 0 }
fun <T, U : T> f13(b: B<U>): Int { if (b.v == null) { if (b.v == null) return 1 }; return 0 }
fun main() {}
// CASE: a value beside a known null
// NAMES:
class D(val v: String?, val i: Int?)
class B<T>(val v: T)
sealed interface S { object O : S; class P : S }
class Q(val s: S?)
fun g1(b: D): Int { if (b.v == null) return when (b.v) { "a" -> 2; else -> 3 }; return 0 }
fun g2(b: D): Int { if (b.v == null) return when (b.v) { null -> 1; "a" -> 2; else -> 3 }; return 0 }
fun g3(b: String?): Int { if (b == null) return when (b) { "a" -> 2; else -> 3 }; return 0 }
fun g4(b: String?): Int { if (b == null) return when (b) { null -> 1; "a" -> 2; else -> 3 }; return 0 }
fun g5(b: B<String?>): Int { if (b.v == null) return when (b.v) { "a" -> 2; else -> 3 }; return 0 }
fun g6(b: B<Int?>): Int { if (b.v == null) return when (b.v) { 1 -> 2; else -> 3 }; return 0 }
fun g7(b: D): Int { if (b.i == null) return when (b.i) { 1 -> 2; else -> 3 }; return 0 }
fun g8(b: String?): Int { if (b == null) return when (b) { "a" -> 2; null -> 1; else -> 3 }; return 0 }
fun g9(b: Q): Int { if (b.s == null) return when (b.s) { S.O -> 2; else -> 3 }; return 0 }
fun g10(b: Int?): Int { if (b == null) return when (b) { 1 -> 2; else -> 3 }; return 0 }
fun g11(b: String?): Int = when (b) { null -> when (b) { "a" -> 2; else -> 3 }; else -> 0 }
fun g12(b: String?): Int = when { b == null -> when (b) { "a", "b" -> 2; else -> 3 }; else -> 0 }
fun main() {}
