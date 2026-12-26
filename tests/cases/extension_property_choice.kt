// Which of several extension properties of a name a use takes: of those
// whose receiver and context arguments fit, the one with the most specific
// receiver, then the one without type parameters, in any order.
// FILE: Main.kt
open class Shape
class Square : Shape()
class Scale
interface Unit1
class Meter : Unit1

val Square.a get() = "plain"
context(s: Scale) val Square.a get() = "context"
context(s: Scale) val Square.b get() = "context"
val Square.b get() = "plain"
val Shape.c get() = "shape"
context(s: Scale) val Square.c get() = "square, context"
context(s: Scale) val Square.d get() = "square, context"
val Shape.d get() = "shape"
context(s: Scale) val Shape.e get() = "shape, context"
val Square.e get() = "square"
context(s: Scale) val Square.f get() = "scale"
context(u: Unit1) val Square.f get() = "unit"

val <T> T.g get() = "any"
val <T> List<T>.g get() = "list"
val <T> List<T>.h get() = "list"
val <T> Collection<T>.h get() = "collection"
val <T> T.i get() = "any"
val <T : Shape> T.i get() = "shape"
val <T> List<T>.j @JvmName("j1") get() = "list"
val List<Int>.j @JvmName("j2") get() = "ints"
val <T> List<Set<T>>.k @JvmName("k1") get() = "sets"
val <T> List<List<T>>.k @JvmName("k2") get() = "lists"
val <T : CharSequence> List<T>.l @JvmName("l1") get() = "chars"
val <T : Number> List<T>.l @JvmName("l2") get() = "numbers"
val Square?.m @JvmName("m1") get() = "nullable"
val Square.m @JvmName("m2") get() = "square"

interface Named<T> {
    context(s: Scale) val T.name: String
    val T.kind: String
}
interface Squares {
    context(s: Scale) val Square.name: String get() = "Squares"
    val Square.kind: String get() = "Squares"
}
open class Names : Named<Square>, Squares {
    context(s: Scale) override val Square.name get() = "Names"
    override val Square.kind get() = "Names"
    val Shape.base get() = "shape"
}
class MoreNames : Names() {
    override val Square.kind get() = "MoreNames"
    val Square.base get() = "square"
    val Shape.a get() = "member"

    context(s: Scale) fun all(q: Square) = listOf(q.name, q.kind, q.base, (q as Shape).base, q.a)
}
interface Left : Squares
interface Right : Squares
class Both : Left, Right { fun kind(q: Square) = q.kind }

var Square.level: Int
    get() = 1
    set(value) { println("square $value") }
var Shape.level: Int
    get() = 2
    set(value) { println("shape $value") }

fun <T : Square> generic(t: T) = t.a + t.i + t.level

fun main() {
    val q = Square()
    println(listOf(q.a, q.b, q.c, q.d, q.e))
    context(Scale()) { println(listOf(q.c, q.d, q.e, q.f)) }
    context(Meter()) { println(listOf(q.a, q.f)) }
    println(listOf(listOf("").g, "".g, listOf("").h, setOf("").h, q.i, "".i))
    println(listOf(listOf(1).j, listOf("").j, listOf(setOf(1)).k, listOf(listOf(1)).k, listOf("").l, listOf(1).l))
    println(listOf(q.m, (null as Square?).m))
    context(Scale()) { println(MoreNames().all(q)) }
    println(Both().kind(q))
    q.level = 5
    q.level += 1
    (q as Shape).level = 7
    println(generic(q))
}
