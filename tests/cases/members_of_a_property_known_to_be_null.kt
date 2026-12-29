// `b.v` known to be null still has the members of its declared type, after `?.`.
class A { fun name() = "a"; val p = "p" }
class Box(val v: A?, val s: String?, val i: Int?)
fun g(b: Box): String? = if (b.v == null) b.v?.name() else "set"
fun i(b: Box): String? = if (b.v == null) b.v?.p else "set"
fun k(b: Box): String? = if (b.v == null) b.v?.let { it.name() } else "set"
fun l(b: Box): Int? = if (b.s == null) b.s?.length else 1
fun o(b: Box): Int? = if (b.i == null) b.i?.plus(1) else 1
fun q(b: Box): Any? = if (b.v == null) b.v.toString() else 1
fun r(b: Box): A? = if (b.v == null) b.v else null
fun s(b: Box?): A? = if (b?.v == null) b?.v else null
fun t(b: Box?): String = if (b?.v == null) b?.v.toString() else ""
fun u(b: Box?): A = if (b?.v == null) b?.v ?: A() else A()
fun v(b: Box): Any? { if (b.v == null) { var x = b.v; x = A(); return x.name() }; return 0 }
fun w(b: Box): String { if (b.v == null) return (b.v ?: A()).name(); return "z" }
class Generic<T>(val v: T?)
fun ofGeneric(b: Generic<String>): Int? = if (b.v == null) b.v?.length else 1
fun ofPath(b: Generic<Box>): Int? = if (b.v != null && b.v.s == null) b.v.s?.length else 1
fun main() { val b = Box(null, null, null); println(listOf(g(b), i(b), k(b), l(b), o(b), q(b), r(b), s(b), t(b), u(b).name(), v(b), w(b), ofGeneric(Generic(null)), ofPath(Generic(b)))) }
