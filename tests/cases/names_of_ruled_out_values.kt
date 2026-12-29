// Which values a `when` needn't cover after an `is`, a cast, a comparison or a branch of another `when`, as K2 has it.
// CASE: sealed classes that share a subclass
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
sealed interface A
interface B : A
sealed interface C : A
sealed interface H : A
sealed interface D : B
interface E : D
sealed interface F : D
data object G : C
data object I : H, F
data object J : H
fun a1(a: A) { when (a) { is D -> when (a) { is E -> {} }; else -> {} } }
fun a2(a: A) { if (a is D) when (a) { is E -> {} } }
fun a3(a: A) { if (a is D) when (a) { is E -> {}; I -> {} } }
fun a4(a: A) { if (a is D) when (a) { is E -> {}; is F -> {} } }
fun a5(a: A) { if (a !is D) return; when (a) { is E -> {} } }
fun a6(a: A) { if (a is D || a is H) when (a) { is E -> {}; is F -> {}; is B -> {}; is H -> {} } }
fun a7(a: A) { if (a is D || a is H) when (a) { is E -> {}; is F -> {}; is H -> {} } }
fun a8(a: A) { if (a is D || a is H) when (a) { is D -> {}; is H -> {} } }
fun a9(a: A) { if (a is D || a is H) when (a) { is B -> {}; is H -> {} } }
fun a10(a: A) { if (a is D || a is H) when (a) { is B -> {}; I -> {}; J -> {} } }
fun a11(a: A) { if (a is D || a is H) when (a) { is B -> {}; J -> {} } }
fun a12(a: A) { if (a is D || a is C) when (a) { is B -> {}; G -> {} } }
fun a13(a: A) { if (a is D || a is C) when (a) { is B -> {}; G -> {}; I -> {} } }
fun a14(a: A) { if (a is H || a is C) when (a) { G -> {}; I -> {}; J -> {} } }
fun a15(a: A) { if (a is H || a is C) when (a) { is B -> {}; G -> {}; J -> {} } }
fun a16(a: A) { when (a) { is D, is C -> when (a) { is B -> {}; G -> {} }; else -> {} } }
fun a17(a: A) { when (a) { is D, is H -> when (a) { is B -> {}; is H -> {} }; else -> {} } }
fun a18(a: A) { when (a) { is H, is C -> when (a) { is B -> {}; G -> {}; J -> {} }; else -> {} } }
fun a19(a: A) { when (a) { is H, is C -> when (a) { G -> {}; I -> {}; J -> {} }; else -> {} } }
sealed interface S
sealed interface S1 : S
sealed interface S2 : S
class X1 : S1
class X2 : S2
class X12 : S1, S2
class Y : S
fun b1(s: S) { if (s is S1) when (s) { is X1 -> {} } }
fun b2(s: S) { if (s is S1) when (s) { is X1 -> {}; is X12 -> {} } }
fun b3(s: S) { if (s is S1) when (s) { is X1 -> {}; is S2 -> {} } }
fun b4(s: S) { if (s is S1 || s is Y) when (s) { is X1 -> {}; is Y -> {} } }
fun b5(s: S) { if (s is S1 || s is Y) when (s) { is X1 -> {}; is X12 -> {}; is Y -> {} } }
fun b6(s: S) { if (s is S1 || s is Y) when (s) { is S1 -> {}; is Y -> {} } }
fun b7(s: S) { if (s is S1 && s is S2) when (s) { is X12 -> {} } }
fun b8(s: S) { if (s is S1 && s is S2) when (s) { is X1 -> {}; is X12 -> {} } }
fun b9(s: S) { if (s is X12) when (s) { is S2 -> {} } }
fun b10(s: S) { if (s is X12 || s is Y) when (s) { is X12 -> {}; is Y -> {} } }
fun b11(s: S) { if (s is X12 || s is Y) when (s) { is S1 -> {}; is Y -> {} } }
fun b12(s: S) { if (s !is S1) when (s) { is X2 -> {}; is Y -> {} } }
fun b13(s: S) { if (s !is S1) when (s) { is S2 -> {}; is Y -> {} } }
fun b14(s: S) { when (s) { is S1 -> when (s) { is X1 -> {} }; else -> {} } }
fun b15(s: S) { when (s) { is S1, is Y -> when (s) { is X1 -> {}; is Y -> {} }; else -> {} } }
fun b16(s: S) { when (s) { is S1, is Y -> when (s) { is X1 -> {}; is X12 -> {}; is Y -> {} }; else -> {} } }
fun b17(s: S) { when (s) { is S1 -> {}; else -> when (s) { is X2 -> {}; is Y -> {} } } }
fun b18(s: S) { when (s) { is X1, is X2 -> when (s) { is S1 -> {}; is X2 -> {} }; else -> {} } }
fun b19(s: S) { when (s) { is X1, is X2 -> when (s) { is X1 -> {}; is X2 -> {} }; else -> {} } }
fun b20(s: S) { when (s) { is X1, is X2 -> when (s) { is X1 -> {} }; else -> {} } }
fun b21(s: S?) { when (s) { null, is X1 -> when (s) { null -> {}; is X1 -> {} }; else -> {} } }
fun b22(s: S?) { if (s == null || s is X1) when (s) { null -> {}; is X1 -> {} } }
fun b23(s: S?) { if (s == null || s is S1) when (s) { null -> {}; is X1 -> {}; is X12 -> {} } }
fun b24(s: S?) { when (s) { null, is S1 -> when (s) { null -> {}; is X1 -> {} }; else -> {} } }
fun b25(s: S?) { when (s) { is X1, null -> when (s) { null -> {}; is X1 -> {} }; else -> {} } }
fun b26(s: S?) { when (s) { null, is X1, is Y -> when (s) { null -> {}; is X1 -> {}; is Y -> {} }; else -> {} } }
fun main() {}
// CASE: nullable types, casts, open classes and an Any
// NAMES:
sealed interface S
sealed interface S1 : S
class X1 : S1
class X2 : S
class X3 : S
interface I : S
open class O1 : S
open class O2 : S
sealed class T
class T1 : T()
class T2 : T()
object T3 : T()
enum class E { X, Y, Z }
fun c1(s: S?) { if (s !is X1?) when (s) { is X2, is X3, is I, is O1, is O2 -> {} } }
fun c2(s: T?) { if (s !is T1?) when (s) { is T2 -> {}; T3 -> {} } }
fun c3(s: T?) { if (s is T1? || s is T2?) when (s) { is T1 -> {}; is T2 -> {}; null -> {} } }
fun c4(s: T?) { when (s) { is T1? -> {}; else -> when (s) { is T2 -> {}; T3 -> {} } } }
fun c5(s: T?) { when (s) { is T1?, is T2? -> when (s) { is T1 -> {}; is T2 -> {}; null -> {} }; else -> {} } }
fun c6(s: Any) { if (s is T1 || s is T2) when (s) { is T1 -> {}; is T2 -> {} } }
fun c7(s: Any?) { if (s is T1 || s is T2) when (s) { is T1 -> {}; is T2 -> {} } }
fun c8(s: Any) { when (s) { is T1, is T2 -> when (s) { is T1 -> {}; is T2 -> {} }; else -> {} } }
fun c9(s: Any) { if (s == E.X) when (s) { E.X -> {} } }
fun c10(s: Any) { when (s) { E.X -> when (s) { E.X -> {} }; else -> {} } }
fun c11(s: Any) { if (s == E.X || s == E.Y) when (s) { E.X -> {}; E.Y -> {} } }
fun c12(s: Any) { when (s) { E.X, E.Y -> when (s) { E.X -> {}; E.Y -> {} }; else -> {} } }
fun c13(s: Any) { if (s == T3) when (s) { T3 -> {} } }
fun c14(s: Any) { if (s == T3 || s is T1) when (s) { T3 -> {}; is T1 -> {} } }
fun c15(s: Any) { when (s) { T3, is T1 -> when (s) { T3 -> {}; is T1 -> {} }; else -> {} } }
fun c16(s: Any): Int { if (s != true && s is Boolean) return when (s) { false -> 1 }; return 0 }
fun c17(s: Any): Int { if (s is Boolean && s != true) return when (s) { false -> 1 }; return 0 }
fun c18(s: Any?): Int { if (s == true) return 1; if (s !is Boolean) return 2; return when (s) { false -> 1 } }
fun c19(s: S) { if (s is O1 || s is O2) when (s) { is O1 -> {}; is O2 -> {} } }
fun c20(s: S) { if (s is O1 || s is X2) when (s) { is O1 -> {}; is X2 -> {} } }
fun c21(s: S) { if (s is O1 || s is I) when (s) { is O1 -> {}; is I -> {} } }
fun c22(s: S) { if (s is X1 || s is I) when (s) { is X1 -> {}; is I -> {} } }
fun c23(s: S) { if (s is X1 || s is X2) when (s) { is X1 -> {}; is X2 -> {} } }
fun c24(s: S) { if (s is S1 || s is X2) when (s) { is S1 -> {}; is X2 -> {} } }
fun c25(s: S) { if (s is S1 || s is O1) when (s) { is S1 -> {}; is O1 -> {} } }
fun c26(s: S) { if (s is S1 || s is O1) when (s) { is S1 -> {}; is O1 -> {}; is I -> {} } }
fun c27(s: S) { if (s is S1 || s is O1) when (s) { is S1 -> {}; is O1 -> {}; is O2 -> {} } }
fun c28(s: T, f: Boolean) { if (f) s as T1 else s as T2; when (s) { is T1 -> {}; is T2 -> {} } }
fun c29(s: T, f: Boolean) { if (f) { s as T1 } else { s as T2 }; when (s) { is T1 -> {}; is T2 -> {} } }
fun c30(s: Any, f: Boolean) { if (f) { s as T1 } else { s as T2 }; when (s) { is T1 -> {}; is T2 -> {} } }
fun c31(s: T) { if ((s as? T1) != null || (s as? T2) != null) when (s) { is T1 -> {}; is T2 -> {} } }
fun c32(s: T?) { when (s) { null, is T1 -> when (s) { null -> {}; is T1 -> {} }; else -> {} } }
fun c33(s: T?) { when (s) { null, T3 -> when (s) { null -> {}; T3 -> {} }; else -> {} } }
fun c34(s: E?) { when (s) { null, E.X -> when (s) { null -> {}; E.X -> {} }; else -> {} } }
fun c35(s: Any?) { when (s) { null, is T1 -> when (s) { null -> {}; is T1 -> {} }; else -> {} } }
fun c36(s: E) { if (s == E.X) when (s) { E.X -> {} } }
fun c37(s: E?) { if (s == E.X || s == E.Y) when (s) { E.X -> {}; E.Y -> {} } }
fun c38(s: T) { if (s == T3) when (s) { T3 -> {} } }
fun c39(s: T) { if (s === T3 || s is T1) when (s) { T3 -> {}; is T1 -> {} } }
fun c40(s: T?) { if (s is T1?) when (s) { is T1 -> {}; null -> {} } }
fun c41(s: T?) { if (s !is T1?) {} else when (s) { is T1 -> {}; null -> {} } }
fun <U : T> c42(s: U) { if (s is T1 || s is T2) when (s) { is T1 -> {}; is T2 -> {} } }
fun <U : T> c43(s: U) { if (s !is T1) when (s) { is T2 -> {}; T3 -> {} } }
fun <U : T> c44(s: U) { when (s) { is T1 -> {}; else -> when (s) { is T2 -> {}; T3 -> {} } } }
fun <U : T?> c45(s: U) { when (s) { null, is T1 -> {}; else -> when (s) { is T2 -> {}; T3 -> {} } } }
fun main() {}
// CASE: null beside a class
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
sealed interface S { fun s() = 1 }
class A(val a: Int) : S
class B(val b: Int) : S
object C : S
enum class E { X, Y, Z }
fun a1(x: String?): Int = when (x) { null, "" -> x.length; else -> 1 }
fun a2(x: Any?): Int = when (x) { !is String?, "" -> 0; else -> x.length }
fun d1(x: Any?): Int = when (x) { null, is String -> x?.length ?: 0; else -> 1 }
fun d2(x: Any?): Int = when (x) { is String, null -> x?.length ?: 0; else -> 1 }
fun d3(x: S?): Int = when (x) { null, is A -> x?.a ?: 0; else -> 1 }
fun d4(x: S?): Int = when (x) { is A, is B, null -> x?.s() ?: 0; else -> 1 }
fun d5(x: S?): Int = when (x) { null, is A -> x.a; else -> 1 }
fun d6(x: S): Int = when (x) { null, is A -> x.a; else -> 1 }
fun d7(x: S?): Int { if (x == null) return 0; return when (x) { null, is A -> x.a; else -> 1 } }
fun d8(x: S): Int = when (x) { null -> x.s(); else -> 1 }
fun d9(x: A): Int = when (x) { null -> x.a; else -> 1 }
fun d10(x: S?): Int { if (x == null) return 0; return when (x) { null -> x.s(); else -> 1 } }
fun d11(x: S?): Int { if (x == null) return 0; return when (x) { null -> when (x) { is A -> 1 }; else -> 1 } }
fun d12(x: Boolean?): Int { if (x == null) return 0; return when (x) { null -> when (x) { true -> 1 }; else -> 7 } }
fun d13(x: E?): Int = when (x) { E.Z, E.Y, null -> 0; null -> when (x) { null -> 1 }; else -> 7 }
fun d14(x: Any?): Int = when (x) { null, null -> x.hashCode(); else -> 1 }
fun d15(x: Any?): Int = when (x) { null, is A? -> x?.a ?: 0; else -> 1 }
fun d16(x: Any?): Int = when (x) { null, is Int -> x ?: 0; else -> 1 }
fun d17(x: Any?): Int = when (x) { is Int, is String, null -> x?.hashCode() ?: 0; else -> 1 }
fun d18(x: S?): Int = when (x) { null, C -> when (x) { null -> 1; C -> 2 }; else -> 1 }
fun d19(x: S?): Int = when (x) { null, is A, is B -> when (x) { null -> 1; is A -> 2; is B -> 3 }; else -> 1 }
fun d20(x: S?): Int { val y = when (x) { null, is A -> x; else -> return 1 }; return y?.a ?: 0 }
fun d21(x: S?): Int { when (x) { null, is A -> {}; else -> return 1 }; return x?.a ?: 0 }
fun d22(x: S?): Int { when (x) { null, is A -> return 1; else -> {} }; return x.s() }
fun <T : S?> d23(x: T): Int = when (x) { null, is A -> x?.a ?: 0; else -> 1 }
fun d25(m: java.util.HashMap<String, S>): Int { val x = m.get("a"); return when (x) { null, is A -> x?.a ?: 0; else -> 1 } }
fun d26(m: Map<String, S?>): Int { val x = m["a"]; return when (x) { null, is A -> x?.a ?: 0; else -> 1 } }
class H(val s: S?)
fun d27(h: H?): Int = when (h?.s) { null, is A -> h?.s?.a ?: 0; else -> h.s.s() }
fun d28(h: H): Int = when (h.s) { null, is A -> h.s?.a ?: 0; else -> h.s.s() }
fun d29(h: H): Int = when (val x = h.s) { null, is A -> x?.a ?: 0; else -> x.s() }
fun d30(x: S?): Int = when (x) { null -> 0; is A, null -> x.a; else -> 1 }
fun d31(x: S?): Int = when (x) { is A? -> x?.a ?: 0; null, is B -> x.b; else -> x.s() }
fun main() {}
// CASE: a class or an object, in both orders
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
sealed class T; class T1 : T(); class T2 : T(); object T3 : T(); object T4 : T()
enum class E { X, Y, Z }
class H(val t: T, val n: T?)
fun a1(s: T) { if (s is T1 || s == T3) when (s) { is T1 -> {}; T3 -> {} } }
fun a2(s: Any) { if (s is T1 || s == T3) when (s) { is T1 -> {}; T3 -> {} } }
fun a3(s: T?) { if (s is T1 || s == T3) when (s) { is T1 -> {}; T3 -> {} } }
fun a4(s: T) { if (s is T1 || s === T3 || s is T2) when (s) { is T1 -> {}; T3 -> {}; is T2 -> {} } }
fun a5(s: T) { if (s is T1 || s is T2 || s == T3) when (s) { is T1 -> {}; T3 -> {}; is T2 -> {} } }
fun a6(s: T) { if (s is T1 || s == T3 || s == T4) when (s) { is T1 -> {}; T3 -> {}; T4 -> {} } }
fun a7(s: T) { if (s !is T1 && s != T3) return; when (s) { is T1 -> {}; T3 -> {} } }
fun a8(s: T) { if (s != T3 && s !is T1) return; when (s) { is T1 -> {}; T3 -> {} } }
fun a9(h: H) { if (h.t is T1 || h.t == T3) when (h.t) { is T1 -> {}; T3 -> {} } }
fun a10(h: H) { if (h.n is T1 || h.n == T3) when (h.n) { is T1 -> {}; T3 -> {} } }
fun a11(h: H) { if (h.n is T1? || h.n == T3) when (h.n) { is T1 -> {}; T3 -> {} } }
fun a12(s: T, c: Boolean) { if (s is T1 || c) when (s) { is T1 -> {}; T3 -> {} } }
fun a13(s: T, c: Boolean) { if (s is T1 || (s == T3 && c)) when (s) { is T1 -> {}; T3 -> {} } }
fun a14(s: T) { if (s is T1 || s != T3) when (s) { is T1 -> {}; T4 -> {}; is T2 -> {} } }
fun a15(s: T) { if (s is T1 || s != T3) when (s) { is T1 -> {}; T4 -> {} } }
fun a16(s: T?) { if (s == null || s == T3) when (s) { null -> {}; T3 -> {} } }
fun a17(s: T?) { if (s is T1? || s != T3) when (s) { is T1 -> {}; T4 -> {}; is T2 -> {}; null -> {} } }
fun a18(s: T) { if (s is T1 || s == T3) { when (s) { is T1 -> {} } } }
fun a19(s: T) { if (s is T1 || s == T3) { when (s) { T3 -> {}; T4 -> {} } } }
fun a20(s: T?) { if (s is T1 || s == T3) { when (s) { is T1 -> {}; T3 -> {}; null -> {} } } }
fun main() {}
