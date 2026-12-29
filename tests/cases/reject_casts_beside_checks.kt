// CASE: only the other way
// REJECT: unresolved reference: p
interface P { fun p(): Int }
interface Q { fun q(): Int }
open class K { fun k(): Int = 1 }
fun b5(x: Any?): Int { if (x is P? && x!!.hashCode() == 1) return 1; return x.p() }
fun b7(x: Any): Int { if (x is P && (x as Q).q() == 1) return 1; return x.p() }
fun b8(x: Any): Int { if (x !is P || (x as Q).q() == 0) return x.p(); return 1 }
fun b15(z: Any, n: Any): Int { var x = z; if (x is P && (if (n is K) { x = n; true } else false) && (x as Q).q() == 1) return x.p(); return 0 }
fun b17(z: Any, n: Any): Int { var x = z; if (x is P && (x as Q).q() == 1 && (if (n is K) { x = n; true } else false)) return x.p(); return 0 }
fun b19(z: Any, n: Any): Int { var x = z; if (x is P && (if (n is K) { x = n; true } else true) && (x as Q).q() == 1) return x.p(); return 0 }
fun b26(x: Any): Int { if ((x as Q).q() == 1 || x is P) return x.p(); return x.q() }
fun main() {}
// CASE: the cast only on one way, or before an assignment
// REJECT: unresolved reference: q
interface P { fun p(): Int }
interface Q { fun q(): Int }
open class K { fun k(): Int = 1 }
fun b6(x: Any): Int { if (x is P && (x as Q).q() == 1) return 1; return x.q() }
fun b9(x: Any): Int { if (x !is P || (x as Q).q() == 0) return x.q(); return 1 }
fun b14(z: Any, n: Any): Int { var x = z; if (x is P && { x = n; true }() && (x as Q).q() == 1) return x.q(); return 0 }
fun b18(z: Any, n: Any): Int { var x = z; if (x is P && (x as Q).q() == 1 && (if (n is K) { x = n; true } else false)) return x.q(); return 0 }
fun b22(x: Any): Int { while (x is P && (x as Q).q() == 1) {}; return x.q() }
fun b30(x: Any): Int = when { x is P && (x as Q).q() == 1 -> 1; else -> x.q() }
fun main() {}
