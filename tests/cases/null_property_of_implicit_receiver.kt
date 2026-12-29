// A property of an implicit receiver that is known to be null has the members of its declared type in a safe call.
class A { val p = 1; fun name() = "a" }
class Box(val v: A?) {
    fun own(): String? = if (v == null) v?.name() else "set"
    fun ofThis(): String? = if (this.v == null) this.v?.name() else "set"
    fun mixed(): String? = if (this.v == null) v?.name() else "set"
}
fun Box.f(): String? = if (v == null) v?.name() else "set"
fun Box.p(): Int? = if (v == null) v?.p else 2
fun g(b: Box): String? = with(b) { if (v == null) v?.name() else "set" }
fun h(b: Box): String? = with(b) { if (v == null) v?.let { it.name() } else "set" }

fun main() {
    val b = Box(null)
    println("${b.own()} ${b.ofThis()} ${b.mixed()} ${b.f()} ${b.p()} ${g(b)} ${h(b)} ${Box(A()).f()}")
}
