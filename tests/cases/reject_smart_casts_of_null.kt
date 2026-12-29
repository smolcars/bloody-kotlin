// CASE: a check that is over, or of another value
// REJECT: unresolved reference: p
interface P { fun p(): Int }
interface Q { fun q(): Int }
open class K { fun k(): Int = 1 }
fun a11(x: Any?): Int? { if (x is P?) return x?.p(); if (x == null) return x?.p(); return 1 }
fun <T> a20(x: T): Int? { val b = x is P?; if (x != null) return 0; return if (b) x?.p() else 1 }
fun <T : Q?> a21(x: T): Int? { val b = x is P?; if (x != null) return 0; return if (b) x?.p() else 1 }
fun d14(z: Any?, y: Any?): Int? { var x = z; x as P?; x = y; if (x != null) return 0; return x?.p() }
fun d16(z: Any?, y: Any?, c: Boolean): Int? { var x = z; x as P?; if (c) x = y; if (x != null) return 0; return x?.p() }
fun d17(z: Any?, y: Any?): Int? { var x = z; x as P?; while (x == null) { x?.p(); x = y }; return 1 }
fun d19(z: Any?, c: Boolean): Int? { if (c) { z as P? }; if (z != null) return 0; return z?.p() }
fun d21(z: Any?, y: Any?): Int? { var x = z; val b = x is P?; x = y; if (x != null) return 0; return if (b) x?.p() else 1 }
fun main() {}
// CASE: no safe call
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver of type
interface P { fun p(): Int }
interface Q { fun q(): Int }
open class K { fun k(): Int = 1 }
fun a2(x: Any?): Int? { val b = x is P?; if (x != null) return 0; return if (b) x.p() else 1 }
fun a13(x: Any?): Int? { val b = x == null; if (x !is Q?) return 1; return if (b) x.q() else 2 }
fun main() {}
