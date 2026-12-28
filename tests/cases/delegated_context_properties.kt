// Delegation with `by` of properties that only differ in their context parameters.
interface Bodies {
    context(s: String) val x: Int get() = s.length
    val x: Int get() = 1
}
class OfBodies(b: Bodies) : Bodies by b
object Nine : Bodies {
    context(s: String) override val x: Int get() = s.length * 100
    override val x: Int get() = 9
}

interface Abstract {
    context(s: String) val y: String
    context(n: Int) val y: String
    val y: String
}
class OfAbstract(a: Abstract) : Abstract by a
object Ys : Abstract {
    context(s: String) override val y: String get() = "of $s"
    context(n: Int) override val y: String get() = "of number $n"
    override val y: String get() = "of nothing"
}

/// The class's own property only takes the place of the one without a context.
class WithOwn(a: Abstract) : Abstract by a { override val y: String get() = "own" }

interface InContext { context(s: String) val z: Int get() = s.length }
interface Plain { val z: Int get() = 3 }
interface Both : InContext, Plain
class OfBoth(b: Both) : Both by b
object Seven : Both { override val z: Int get() = 7 }

fun main() {
    val b: Bodies = OfBodies(Nine)
    println(b.x)
    println(with("four") { b.x })
    for (a in listOf<Abstract>(OfAbstract(Ys), WithOwn(Ys))) {
        println(a.y)
        println(with("text") { a.y })
        println(with(5) { a.y })
    }
    println((OfBoth(Seven) as Plain).z)
}
