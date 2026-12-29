// CASE: another value, or another way
// REJECT: unresolved reference: q
interface Q { fun q(): Int }
fun f1(z: Any?): Int { var x = z; val n = x as Q?; x = 1; return if (n != null) x.q() else 1 }
fun f2(z: Any?): Int { var x = z; return if ((x as Q?) != null && run { x = 1; true }) x.q() else 1 }
fun f3(x: List<Any?>): Int = if ((x[0] as Q?) != null) x[0].q() else 1
fun main() {}
// CASE: it may be null
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver of type
interface Q { fun q(): Int }
fun f1(x: Any?): Int = if ((x as Q?) != null || x == null) x.q() else 1
fun f2(x: Any?): Int { if ((x as Q?) == null) return x.q(); return 1 }
fun main() {}
