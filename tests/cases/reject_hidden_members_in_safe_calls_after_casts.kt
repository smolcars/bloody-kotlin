// REJECT: it is private in
// A safe call only asks the type of the smart cast, which doesn't have the private members of `A` nor the protected ones that `Square`
// overrides. With a plain call all of these compile.
class Box(val v: A)
open class A {
    private val p = 1
    private var v = 1
    private fun f() = 2
    fun property(a: A): Any? = if (a is B) a?.p else 0
    fun function(a: A): Any? = if (a is B) a?.f() else 0
    fun ofNullable(a: A?): Any? = if (a is B) a?.p else 0
    fun functionOfNullable(a: A?): Any? = if (a is B) a?.f() else 0
    fun assigned(a: A) { if (a is B) a?.v = 3 }
    fun chain(b: Box?): Any? = if (b?.v is B) b?.v?.p else 0
    fun functionOfChain(b: Box?): Any? = if (b?.v is B) b?.v?.f() else 0
}
class B : A()

open class Shape {
    protected open fun kind(): Any = "shape"
    protected open val k: Any = "k"
    protected open var w: Any = "w"
    fun function(a: Shape): Any? = if (a is Square) a?.kind() else 0
    fun property(a: Shape): Any? = if (a is Square) a?.k else 0
    fun assigned(a: Shape) { if (a is Square) a?.w = 2 }
}
class Square : Shape() {
    override fun kind(): String = "square"
    override val k: String = "sk"
    override var w: Any = "sw"
}
