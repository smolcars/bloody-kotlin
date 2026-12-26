// The function that supplies inherited default values is the interface's: it takes a box for a T
// and for a value class. A call that passes every argument is the override's own.
interface Pairs<T> {
    fun T.pair(other: String = "default"): String
    fun T.same(n: Int = 1): T
    context(t: T) fun inContext(n: Int = 2): String
}
class Numbers : Pairs<Int> {
    override fun Int.pair(other: String) = "$this$other"
    override fun Int.same(n: Int) = this + n
    context(t: Int) override fun inContext(n: Int) = "$t$n"
}
class Names : Pairs<Name> {
    override fun Name.pair(other: String) = "$this$other"
    override fun Name.same(n: Int) = Name(text + n)
    context(t: Name) override fun inContext(n: Int) = "$t$n"
}
interface Shown { fun show(n: Int = 1): String; fun String.show(n: Int = 1): String }
@JvmInline value class Name(val text: String) : Shown {
    override fun show(n: Int) = text + n
    override fun String.show(n: Int) = text + this + n
    fun all() = "x".show() + "y".show(2) + show() + show(3)
}

fun main() {
    with(Numbers()) { println(1.pair() + 1.pair("x") + 1.same() + 1.same(5) + with(7) { inContext() + inContext(3) }) }
    with(Names()) { println(Name("a").pair() + Name("a").pair("x") + Name("a").same() + Name("b").same(5).text) }
    with(Names()) { println(with(Name("c")) { inContext() + inContext(3) }) }
    println(Name("d").show() + Name("e").show(2) + Name("f").all())
    println(with(Name("g")) { "x".show() + "y".show(2) + show() })
}
