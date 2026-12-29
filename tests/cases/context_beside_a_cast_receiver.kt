// The type of a cast receiver says which context a call takes, though a nearer one is of the same class.
class Foo<T>(val n: String)
class Bar<T>
context(_: Foo<T>) fun <T> Bar<T>.bar() { println(contextOf<Foo<T>>().n) }
fun withNothing(block: Foo<Nothing>.() -> Unit) { Foo<Nothing>("nothing").block() }
context(f: Foo<Int>) fun Bar<Unit>.cast() {
    this as Bar<Int>
    withNothing {
        context(f) { bar() }
        bar()
    }
}
context(f: Foo<Unit>) fun Bar<Unit>.plain() {
    withNothing { context(f) { bar() }; bar() }
}
fun main() {
    context(Foo<Int>("int")) { Bar<Unit>().cast() }
    context(Foo<Unit>("unit")) { Bar<Unit>().plain() }
}
