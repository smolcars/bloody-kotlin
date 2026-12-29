// CASE: in the class file
abstract class A {
    protected var String.a: Int
        get() = 1
        set(value) { println(value) }
    var String.b: Int
        get() = 1
        protected set(value) { println(value) }
    internal var String.c: Int
        get() = 1
        set(value) { println(value) }
    protected abstract var String.d: Int
    protected open var String.e: Int
        get() = 1
        set(value) { println(value) }
}
class B : A() {
    override var String.d: Int
        get() = 2
        set(value) { println("d $value") }
    public override var String.e: Int
        get() = 2
        set(value) { println("e $value") }
    fun use() { "".a = 1; "".b = 2; "".c = 3; "".d = 4; "".e = 5; println("".a + "".b + "".c + "".d + "".e) }
}
fun main() {
    for (c in listOf(A::class.java, B::class.java)) println(c.declaredMethods.map { it.toString() }.filter { "$" !in it }.sorted().joinToString("\n"))
    B().use()
}
