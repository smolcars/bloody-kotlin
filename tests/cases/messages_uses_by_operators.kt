// MESSAGES:
// An operator on a property uses it, and calls the operator's function.
package p

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Fresh

@Fresh class Num { operator fun inc() = this; operator fun plus(o: Int) = this }
@OptIn(Fresh::class) class Box { var n = Num(); }

fun property(b: Box) { b.n++; ++b.n; b.n += 1 }
