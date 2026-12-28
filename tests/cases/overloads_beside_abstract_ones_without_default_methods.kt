// OPTIONS: -jvm-default=disable
// An abstract member doesn't take the body of another one away that has the same name but other type arguments or context parameters.
interface Texts { fun f(xs: List<String>): String = "texts ${xs.size}" }
interface Numbers { fun f(xs: List<Int>): Int }
class Both : Texts, Numbers { override fun f(xs: List<Int>) = xs.sum() }

interface Sized { context(s: String) val size: Int get() = s.length }
interface Fixed { val size: Int }
class SizedAndFixed : Sized, Fixed { override val size = 5 }

interface Two {
    context(s: String) val x: Int get() = s.length
    val x: Int get() = 1
}
class HasTwo : Two

interface Shown { val List<String>.shown: String get() = "shown $size" }
interface Counted { val List<Int>.shown: Int }
class ShownAndCounted : Shown, Counted {
    override val List<Int>.shown get() = sum()
    fun both() = listOf("a").shown + listOf(4).shown
}

@JvmInline value class Meters(val count: Int)
interface Measured {
    context(m: Meters) val length: Int get() = m.count
    context(m: Meters) var changed: Int
        get() = m.count + 1
        set(value) { println("changed to $value") }
}
class HasLength : Measured

interface Counting { context(s: String) val Int.n: Int get() = s.length }
interface Plain { val Int.n: Int }
class CountingAndPlain : Counting, Plain { override val Int.n: Int get() = 2 }
class PlainAndCounting : Plain, Counting { override val Int.n: Int get() = 3 }

interface WithBodies {
    fun String.f(): Int = 1
    val String.p: Int get() = 1
    context(s: String) val q: Int get() = s.length
}
abstract class WithoutBodies : WithBodies {
    abstract override fun String.f(): Int
    abstract override val String.p: Int
    context(s: String) abstract override val q: Int
}
class HasBodies : WithoutBodies() {
    override fun String.f() = length
    override val String.p get() = length + 1
    context(s: String) override val q get() = 9
}

fun main() {
    println(Both().f(listOf("a")) + Both().f(listOf(1, 2)) + (Both() as Texts).f(listOf()))
    println(SizedAndFixed().size)
    println(with("abc") { (SizedAndFixed() as Sized).size })
    println(HasTwo().x)
    println(HasTwo::class.java.declaredMethods.map { "${it.name}${it.parameterCount}" }.sorted())
    println(ShownAndCounted().both())
    with(Meters(3)) { HasLength().changed = HasLength().length + HasLength().changed }
    for (both in listOf(CountingAndPlain(), PlainAndCounting())) {
        println(with(both as Plain) { 5.n })
        println(with(both as Counting) { with("abcd") { 5.n } })
        println(both::class.java.declaredMethods.map { "${it.name}${it.parameterCount}" }.sorted())
    }
    println(with(HasBodies()) { "abc".f() + "abc".p })
    println(with<WithBodies, Int>(HasBodies()) { "ab".f() + "ab".p })
    println(with("abc") { (HasBodies() as WithBodies).q })
}
