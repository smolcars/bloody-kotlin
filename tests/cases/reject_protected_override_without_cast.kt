// REJECT: kind
// FILE: J.java
public class J { public static Square make() { return new Square(); } }
// FILE: Main.kt
// None of these is a smart cast from `Shape`, whose code can't use what `Square` overrides.
class Box<V>(val v: V)
open class Shape {
    protected open fun kind(): Any = "shape"
    protected open val k: Any = 1
    fun nullable(s: Square?): Any = if (s != null) s.kind() else 0
    fun platform(): Any { val s = J.make(); return if (s != null) s.kind() else 0 }
    fun safe(b: Box<Square>?): Any? = b?.v?.kind()
    fun safeProperty(b: Box<Square>?): Any? = b?.v?.k
    fun safeAfterCast(b: Box<Shape>?): Any? = if (b?.v is Square) b?.v?.kind() else 0
    fun toInterface(x: Square): Any = if (x is Plain) x.kind() else 0
    fun propertyToInterface(x: Square): Any = if (x is Plain) x.k else 0
    fun toSubclass(x: Square): Any = if (x is Sub) x.kind() else 0
    fun propertyToSubclass(x: Square): Any = if (x is Sub) x.k else 0
}
interface Plain
open class Square : Shape() { override fun kind(): String = "square"; override val k: String = "2" }
class Sub : Square() { override fun kind(): String = "sub"; override val k: String = "3" }
