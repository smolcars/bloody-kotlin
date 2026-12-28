// MESSAGES:
// `++` and `--` use the value of a property like that of a variable, at the operator too.
package p

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Fresh

@Fresh class New
class Box<T>(val v: T) { operator fun inc() = this; operator fun dec() = this }
class H { @OptIn(Fresh::class) var c: Box<New> = Box(New()); fun inside() { this.c++; --c } }

fun of(h: H) { val a = h.c++; val b = ++h.c; h.c--; println("$a $b") }
fun H.implicit() { c++; --c }
fun safe(h: H?) { h?.c++ }
fun local(h: H) { var c = h.c; val d = c++; ++c; println(d) }
