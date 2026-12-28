// The companion object of a functional interface has an `invoke` for what is no function.
// It is nearer than a class of the same name further out, also for the names of built-in types.
class Cmp(val top: Any) {
    override fun toString() = "wrong"
}

fun interface Action {
    fun run(): kotlin.String

    companion object {
        operator fun invoke(n: Int) = "action $n"
    }
}

class Named {
    typealias Byte = Int

    fun interface Cmp {
        fun run(): kotlin.String

        companion object {
            operator fun invoke(n: Int) = "cmp $n"
        }
    }

    fun ofNumber(): Any = Cmp(66)
    fun ofLambda() = Cmp { "lambda" }.run()
    fun ofFunction(f: () -> kotlin.String) = Cmp(f).run()
}

class BuiltIn(val f: () -> kotlin.String) {
    typealias Char = Action

    fun ofNumber(): Any = Char(66)
    fun ofProperty() = Char(f).run()
}

class OfJava {
    typealias Char = java.lang.Runnable

    fun run() = Char { println("java") }.run()
}

class OfArray {
    typealias Char = IntArray

    fun size() = Char(66).size
}

class Abstract {
    abstract class String(val n: Int)

    fun make(): Any = "[" + String() + "]"
}

fun main() {
    println(Action(1))
    println(Action { "run" }.run())
    println(Named().ofNumber())
    println(Named().ofLambda())
    println(Named().ofFunction { "function" })
    println(BuiltIn { "" }.ofNumber())
    println(BuiltIn { "property" }.ofProperty())
    OfJava().run()
    println(OfArray().size())
    println(Abstract().make())
}
