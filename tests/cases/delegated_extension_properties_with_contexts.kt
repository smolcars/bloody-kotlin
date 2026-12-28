// An interface has two extension properties that differ only in a context parameter. A class delegates both, or declares one of them.
interface Two {
    context(s: String) val Int.n: Int
    val Int.n: Int
}
class Impl : Two {
    context(s: String) override val Int.n: Int get() = s.length
    override val Int.n: Int get() = 7
}
class Delegated(two: Two) : Two by two
class HasOwn(two: Two) : Two by two { override val Int.n: Int get() = 8 }

interface WithContext { context(s: String) val Int.n: Int }
interface Plain { val Int.n: Int }
class ImplWithContext : WithContext { context(s: String) override val Int.n: Int get() = s.length }
class ImplPlain : Plain { override val Int.n: Int get() = 9 }
class Both(a: WithContext, b: Plain) : WithContext by a, Plain by b

fun main() {
    for (two in listOf(Delegated(Impl()), HasOwn(Impl()))) {
        println(with(two) { 1.n })
        println(two::class.java.declaredMethods.map { "${it.name}${it.parameterCount}" }.sorted())
    }
    val both = Both(ImplWithContext(), ImplPlain())
    println(with(both as Plain) { 1.n })
    println(with(both as WithContext) { with("abc") { 1.n } })
}
