// A cast to a type parameter is unchecked, also of a value that is smart cast to several types, unless it can never succeed.
// NAMES:
interface P { fun p(): Int }
interface Q { fun q(): Int }
open class K { fun k(): Int = 1 }
open class K2 { fun k2(): Int = 1 }
class F { fun f(): Int = 1 }
class G<T>(val v: T)
fun <T, S> cast1(x: T): S? { if (x is P) return x as S; return null }
fun <T, S> cast2(x: T): S? { if (x is P) return x as? S; return null }
fun <T, S : P> cast3(x: T): S? { if (x is P) return x as S; return null }
fun <T, S : K> cast4(x: T): S? { if (x is P) return x as S; return null }
fun <T, S : K> cast5(x: T): S? { if (x is K) return x as S; return null }
fun <T, S : K> cast6(x: T): S? { if (x is K && x is P) return x as S; return null }
fun <T, S : K2> cast7(x: T): S? { if (x is K && x is P) return x as S; return null }
fun <T, S : F> cast8(x: T): S? { if (x is Q && x is P) return x as S; return null }
fun <T> cast9(x: T, y: T): T? { if (x is Q && x is P) return x as T; return null }
fun <T, S : T> cast10(x: T): S? { if (x is Q && x is P) return x as S; return null }
fun <T, S> cast11(x: T): S? { if (x is Q && x is P) return x as S; return null }
fun <T, S> cast12(x: T): S? { if (x is Q? && x is P?) return x as S; return null }
fun <T, S : Any> cast13(x: T): S? { if (x is Q? && x is P?) return x as S; return null }
fun <S> cast14(x: Any): S? { if (x is Q && x is P) return x as S; return null }
fun <S : K> cast15(x: Any): S? { if (x is Q && x is P) return x as S; return null }
fun <S : K> cast16(x: Any): S? { if (x is K2 && x is P) return x as S; return null }
fun <S> cast17(x: Any): S? { if (x is String && x is Comparable<*>) return x as S; return null }
fun <S : K> cast18(x: Any): S? { if (x is String && x is P) return x as S; return null }
fun <T, S> cast19(x: T): S? { if (x is String) return x as S; return null }
fun <T, S : Number> cast20(x: T): S? { if (x is Int) return x as S; return null }
fun <T, S : Number> cast21(x: T): S? { if (x is String) return x as S; return null }
fun <T, S> cast22(x: T): S? { if (x != null) return x as S; return null }
fun <T, S> cast23(x: T & Any): S? { if (x is P) return x as S; return null }
fun <T, S> cast24(x: T): List<S>? { if (x is List<*>) return x as List<S>; return null }
fun <T, S> cast26(x: T): S? { x as P; x as Q; return x as S }
fun <T, S> cast27(x: T): S? { x as P; x as Q; return x as? S }
fun <T, S> cast28(i: T): S? { var x = i; if (x is P) return x as S; return null }
fun <T, S> cast29(x: G<T>): S? { if (x.v is P) return x.v as S; return null }
fun <T : K, S : K> cast30(x: T): S? { if (x is P) return x as S; return null }
fun <T : K, S : K2> cast31(x: T): S? { if (x is P) return x as S; return null }
fun <T : F, S : P> cast32(x: T): S? = x as S
fun <T : K, S : K> cast33(x: T): S = x as S
fun <T : K, S : K2> cast34(x: T): S = x as S
fun <T, S> cast35(x: T): S = x as S
fun <T, S : T> cast36(x: T): S = x as S
inline fun <T, reified S> cast37(x: T): S? { if (x is P) return x as S; return null }
fun <T, S> cast38(x: T): S? { return if (x is P && x is Q) (x as S) else null }
fun <T, S> cast39(x: T): S? { return if (x is P) (x as S?) else null }
fun <T, S> cast40(x: T): S? { if (x is G<*>) return x as S; return null }
fun <T, S> cast41(x: T): G<S>? { if (x is G<*>) return x as G<S>; return null }
fun <T, S> cast42(x: T): S? { if (x is P) { if (x is Function0<*>) return x as S }; return null }
fun <T, S> never12(x: T): S? { x as K; x as K2; return x as S }
fun <T, S : K> never13(x: T): S? { x as K; x as K2; return x as S }
fun <T, S : K> never14(x: T): S? { x as K2; x as F; return x as S }
fun <T : K, S : K2> never15(x: T): S? { x as P; x as K2; return x as S }
fun <T : K, S : K2> never16(x: T): S? { x as P; x as K2; x as F; return x as S }
fun <T : K, S : K2> never17(x: T): S? { x as P; x as F; return x as S }
fun <T : K, S : K2> never18(x: T): S? { x as P; return x as S }
fun <T : K, S : K2> never19(x: T): S? { x as F; return x as S }
fun <T : K, S : K2> never20(x: T): S? { x as K2; return x as S }
fun <T : K, S : P> never21(x: T): S? { x as K2; x as P; return x as S }
fun <S : K> class1(x: Any): S? { if (x is P) return x as S; return null }
fun <S : K> class2(x: Any?): S? { if (x is P) return x as S; return null }
fun <T, S : K> class3(x: T): S? { if (x is P) return x as S; return null }
fun <T : Any, S : K> class4(x: T): S? { if (x is P) return x as S; return null }
fun <T : Q, S : K> class5(x: T): S? { if (x is P) return x as S; return null }
fun <T : K2, S : K> class6(x: T): S? { if (x is P) return x as S; return null }
fun <S : K> class7(x: P): S? = x as S
fun <T : P, S : K> class8(x: T): S? = x as S
fun <T, S : K> class9(x: T): S? = x as S
fun <T> class10(x: T): K? { if (x is P) return x as K; return null }
fun class11(x: Any): K? { if (x is P) return x as K; return null }
fun <T, S : K> class12(x: T): S? { if (x is P && x is Q) return x as S; return null }
fun <T, S : K> class13(x: T & Any): S? { if (x is P) return x as S; return null }
fun <T, S : Q> class14(x: T): S? { if (x is P) return x as S; return null }
fun <T> class15(x: T): Q? { if (x is P) return x as Q; return null }
fun <T, S : K> class16(x: T): S? { x as P; return x as S }
fun <T, S : K> class17(x: T): S? { if (x is K2) return x as S; return null }
fun <T, S : K> class18(x: T): S? { if (x is P?) return x as S; return null }
open class Two<A, B>
class Sub<A, B> : Two<A, B>()
class Swap<A, B> : Two<B, A>()
interface One<A>
class Impl<A> : One<A>, P { override fun p(): Int = 1 }
fun <S> star1(x: Map<*, String>): Any = x as HashMap<S, String>
fun <S> star2(x: Two<*, String>): Any = x as Sub<S, String>
fun <S> star3(x: Two<*, String>): Any = x as Sub<Int, String>
fun <S> star4(x: Two<*, String>): Any = x as Sub<S, Int>
fun <S> star5(x: Two<*, S>): Any = x as Swap<S, Int>
fun <S> star6(x: Two<*, S>): Any = x as Swap<S, *>
fun <S> star7(x: Two<*, S>): Any = x as Swap<*, S>
fun <S> star8(x: Any): Any = if (x is Collection<*> && x is P) x as List<S> else ""
fun <S> star9(x: Any): Any = if (x is Collection<*>) x as List<S> else ""
fun <S> star10(x: Any): Any = if (x is Two<*, *> && x is P) x as Sub<S, String> else ""
fun <S> star11(x: Two<*, String>): Any = if (x is P) x as Sub<S, String> else ""
fun <S> star12(x: Two<Int, String>): Any = if (x is P) x as Sub<S, String> else ""
fun <S> star13(x: Two<Int, String>): Any = if (x is P) x as Two<S, String> else ""
fun <S> star14(x: Two<Int, String>): Any = if (x is P) x as Swap<String, Int> else ""
fun <S> star15(x: One<*>): Any = if (x is P) x as Impl<S> else ""
fun <S> star16(x: One<S>): Any = if (x is P) x as Impl<S> else ""
fun <S> star17(x: One<out S>): Any = if (x is P) x as Impl<S> else ""
fun <S> star18(x: One<out S>): Any = if (x is P) x as Impl<out S> else ""
fun <S> star19(x: One<*>): Any = if (x is P) x as Impl<*> else ""
fun <S> star20(x: Collection<S>): Any = if (x is P) x as List<S> else ""
fun <S> star21(x: Collection<S>): Any = if (x is P && x is List<*>) x as List<S> else ""
fun <S> star22(x: Collection<S>): Any = if (x is List<*>) x as List<S> else ""
fun <S> star23(x: Any): Any = if (x is Collection<*> && x is List<*>) x as MutableList<S> else ""
fun <S> star24(x: Collection<S>): Any = if (x is List<*> && x is P) x as MutableList<S> else ""
fun <S> star25(x: Collection<S>): Any = if (x is List<*>) x as MutableList<S> else ""
fun <T, S> star26(x: T): Any = if (x is Collection<*>) x as List<S> else ""
fun <T, S> star27(x: T): Any = if (x is Map<*, *>) x as Map<String, S> else ""
fun <T, S> star28(x: T): Any = if (x is Map<*, *> && x is P) x as Map<String, S> else ""
fun <T, S> star29(x: T): Any = if (x is P) x as Map<String, S> else ""
fun <T : P, S> star30(x: T): Any = if (x is Collection<*>) x as List<S> else ""
fun <T : Collection<S>, S> star31(x: T): Any = if (x is P) x as List<S> else ""
fun <T : Collection<S>, S> star32(x: T): Any = x as List<S>
class AnySub<A : Any, B> : Two<A, B>()
class NumberSub<A : Number, B> : Two<A, B>()
fun bounded1(x: Two<*, String>): Any = x as AnySub<out Any, String>
fun bounded2(x: Two<*, String>): Any = x as NumberSub<out Number, String>
fun bounded3(x: Two<*, String>): Any = x as Sub<out Any?, String>
fun bounded4(x: Two<*, String>): Any = x as Sub<out Any, String>
fun bounded6(x: Two<*, String>): Any = x as NumberSub<*, String>
fun bounded7(x: Any): Any = x as AnySub<out Any, *>
fun bounded8(x: Any): Any = x as NumberSub<out Number, *>
fun bounded9(x: Two<*, *>): Any = x as NumberSub<out Number, *>
