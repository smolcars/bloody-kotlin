// REJECT: length
// The code of `Shape` calls its own protected members on a value that is smart cast to `Square`, not the overrides, whose types are narrower.
interface Plain
class Box<V>(val v: V)
open class Shape {
    protected open fun kind(): Any = "shape"
    protected open val k: Any = 1
    fun <T> later(t: T): Any where T : Plain, T : Shape = if (t is Square) t.k.length else 0
    fun <T> laterCall(t: T): Any where T : Plain, T : Shape = if (t is Square) t.kind().length else 0
    fun boxed(b: Box<Shape>): Any = if (b.v is Square) b.v.k.length else 0
    fun boxedCall(b: Box<Shape>): Any = if (b.v is Square) b.v.kind().length else 0
    fun plain(t: Shape): Any = if (t is Square) t.k.length else 0
    fun Shape.ext(): Any = if (this is Square) this.k.length else 0
    fun Shape.extCall(): Any = if (this is Square) this.kind().length else 0
    fun own(): Any = if (this is Square) this.k.length else 0
    fun ownCall(): Any = if (this is Square) this.kind().length else 0
    fun implicit(): Any = if (this is Square) k.length else 0
    fun implicitCall(): Any = if (this is Square) kind().length else 0
}
open class Square : Shape() { override fun kind(): String = "square"; override val k: String = "2" }

interface A { var x: Any }
interface B { var x: String }
fun <T> readFirst(t: T): Int where T : A, T : B = t.x.length
