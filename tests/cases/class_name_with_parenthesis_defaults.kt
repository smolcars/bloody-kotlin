// Default values, copies and hidden constructors whose parameters have a class with a `)` in its name.
class `A)J`(val v: Int)
@JvmInline value class Meters(val m: Long)
@JvmInline value class Name(val text: String)

data class Pair2(val a: `A)J`, val b: Long, val c: `A)J` = a)
class Many(val a: `A)J`, val b: Long = 4L, val c: Double = 1.5, val s: String = "s$b")
class Hidden private constructor(val a: `A)J`, val m: Meters) {
    companion object { fun of(a: `A)J`) = Hidden(a, Meters(5L)) }
}
class Measured(val a: `A)J`, val m: Meters = Meters(6L))
enum class Level(val a: `A)J`, val b: Long = 8L) {
    LOW(`A)J`(1)), HIGH(`A)J`(2), 9L) { override fun up(x: `A)J`, y: Long) = y + x.v };
    open fun up(x: `A)J`, y: Long = 3L): Long = y
}
class Overloads @JvmOverloads constructor(val a: `A)J`, val l: Long = 1L) {
    @JvmOverloads fun f(a: `A)J`, l: Long = 2L, s: String = "x"): String = s + l + a.v
    companion object { @JvmStatic @JvmOverloads fun g(a: `A)J`, d: Double = 2.5): Double = a.v * d }
}
sealed class Base(val a: `A)J`, val n: Name?)
class Derived(a: `A)J`, n: Name? = Name("d")) : Base(a, n)

fun top(a: `A)J`, m: Meters? = null, n: Name? = Name("n"), l: Long = 7L): String = "${a.v} $m $n $l"
fun `A)J`.ext(other: `A)J` = this, by: Long = 2L): Long = (v + other.v) * by
fun outer(a: `A)J`): Long {
    fun local(b: `A)J` = a, l: Long = 5L): Long = b.v + l
    return local() + local(l = 1L) + local(`A)J`(10))
}
interface Shape {
    fun area(a: `A)J`, scale: Long = 3L): Long = a.v * scale
    fun name(a: `A)J`): String
}
class Square : Shape {
    override fun name(a: `A)J`) = "square" + a.v
    override fun area(a: `A)J`, scale: Long): Long = super.area(a, scale) + 1
}

fun main() {
    val a = `A)J`(3)
    val p = Pair2(a, 1L)
    println(p.copy(b = 2L).b); println(p.copy(c = `A)J`(9)).c.v); println(p == p.copy()); println(p.component2())
    println(Many(a).s); println(Many(a, c = 2.0).c); println(Many(a, 5L).s)
    println(Hidden.of(a).m); println(Measured(a).m); println(Measured(a, Meters(1L)).m)
    for (l in Level.entries) println("$l ${l.a.v} ${l.b} ${l.up(a)} ${l.up(a, 10L)}")
    println(Overloads(a).f(a)); println(Overloads(a, 3L).f(a, s = "y")); println(Overloads.g(a))
    println(Overloads::class.java.constructors.map { it.toString() }.sorted())
    println(Overloads::class.java.methods.filter { it.name == "f" || it.name == "g" }.map { it.toString() }.sorted())
    println(Derived(a).n); println(Derived(a, null).n)
    println(top(a)); println(top(a, Meters(2L), null)); println(top(a, l = 1L))
    println(a.ext()); println(a.ext(by = 3L)); println(outer(a))
    val s: Shape = Square()
    println(s.area(a)); println(s.area(a, 4L)); println(s.name(a))
    val make: (`A)J`, Meters) -> Measured = ::Measured
    println(make(a, Meters(12L)).m)
}
