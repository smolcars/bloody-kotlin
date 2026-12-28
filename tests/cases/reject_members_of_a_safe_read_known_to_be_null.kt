// REJECT: unresolved reference: name
// REJECT: unresolved reference: p
// REJECT: unresolved reference: length
// As in K2, `b?.v` known to be null is a `Nothing?` and nothing else, unlike `b.v`.
class A { fun name() = "a"; val p = "p" }
class Box(val v: A?, val s: String?)
fun function(b: Box?): String? = if (b?.v == null) b?.v?.name() else "set"
fun property(b: Box?): String? = if (b?.v == null) b?.v?.p else "set"
fun inLambda(b: Box?): String? = if (b?.v == null) b?.v?.let { it.name() } else "set"
fun ofString(b: Box?): Int? = if (b?.s == null) b?.s?.length else 1
