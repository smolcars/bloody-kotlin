// REJECT: no function 'invoke' takes
// An explicit `invoke` takes the context argument as its first one: only that is reported.
class A
inline fun f(crossinline block: context(A) (Int) -> Int, noinline other: () -> Int = { block.invoke(1) }) = other()

fun main() = println(f { it })
