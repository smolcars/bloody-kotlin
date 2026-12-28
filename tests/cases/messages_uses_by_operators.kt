// MESSAGES:
// An operator on a property or an element uses it, and calls the operator's function.
package p

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Fresh

@Fresh class Num { operator fun inc() = this; operator fun plus(o: Int) = this }
@OptIn(Fresh::class) class Box { var n = Num(); operator fun get(i: Int) = Num(); operator fun set(i: Int, v: Num) {} }

fun property(b: Box) { b.n++; ++b.n; b.n += 1 }
fun element(b: Box) { b[0]++; b[0] += 1; val k = b[1]++ }
