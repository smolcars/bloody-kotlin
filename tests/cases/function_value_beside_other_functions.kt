// A member and a function value of the same name: the member if both take the arguments, the value if only it does. An
// extension function comes after both, and so does a member property that only an extension `invoke` can call.
class Two { fun block(f: () -> Int) = "member ${f()}" }
fun both(xs: List<Two>, block: Two.(() -> Int) -> String) = xs[0].block { 1 }

class OnlyValue { fun block(f: (Int, Int) -> Int) = "member" }
fun onlyValue(xs: List<OnlyValue>, block: OnlyValue.((Int) -> Int) -> String) = xs[0].block { i -> i + 1 }

class Beside { fun block(a: String) = "member" }
fun Beside.block(a: Long) = "extension"
fun extension(xs: List<Beside>, block: Beside.(Int) -> String) = xs[0].block(1L) + " " + xs[0].block(1) + " " + xs[0].block("a")

class Invoked(val n: Int)
operator fun Invoked.invoke(a: Int) = "invoke $n $a"
class HasInvoked(val block: Invoked)
fun invoked(xs: List<HasInvoked>, block: HasInvoked.(Int) -> String) = xs[0].block(1)
fun invokedOther(xs: List<HasInvoked>, block: HasInvoked.(String) -> String) = xs[0].block("a") + " " + xs[0].block(2)

fun main() {
    println(both(listOf(Two())) { "value" })
    println(onlyValue(listOf(OnlyValue())) { "value ${it(1)}" })
    println(extension(listOf(Beside())) { "value" })
    println(invoked(listOf(HasInvoked(Invoked(3)))) { "value" })
    println(invokedOther(listOf(HasInvoked(Invoked(4)))) { "value" })
}
