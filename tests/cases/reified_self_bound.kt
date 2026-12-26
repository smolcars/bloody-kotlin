// A reified type parameter needs more than its own bound, which the other side
// of an elvis, the other branches or the outer call give it.
enum class E { A, B;

    fun mine() = "mine $name"
}

inline fun <reified X : Enum<X>> find(name: String): X? = enumValues<X>().firstOrNull { it.name == name }
fun <X : Enum<X>> maybe(name: String): X? = null
fun kind(x: E?) = "E"
fun kind(x: Any?) = "Any"
fun known(): E? = null

fun parse(s: String?) = s?.let { find(it) } ?: E.A

fun main() {
    println(parse("B").mine() + parse("C") + parse(null))
    val s: String? = "B"
    println((find("B") ?: E.A).mine())
    println((s?.takeIf { it.isNotEmpty() }?.let { x -> x.let { find(it) } } ?: E.A).mine())
    println((s?.let { find(it) } ?: s?.let { find(it.trim()) } ?: E.A).mine())
    println((known() ?: s?.let { find(it) })?.mine())
    println((if (s == null) E.A else s.let { find(it) })?.mine())
    println((try { s!!.let { find(it) } } catch (e: Exception) { E.A })?.mine())
    println(listOf("A", "C").map { find(it) ?: E.B }.map { it.mine() })
    println("${s?.let { find(it) } ?: E.A}")
    // One that isn't reified has its bound's own type.
    val either = known() ?: maybe("B")
    println(kind(either))
    val other = s?.let { maybe(it) } ?: E.A
    println(kind(other))
}
