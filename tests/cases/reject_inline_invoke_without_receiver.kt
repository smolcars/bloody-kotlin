// REJECT: no function 'invoke' takes 0 arguments
// A nearer receiver isn't passed to an invoke that is written out, in a default value or a body.
class A

inline fun inDefault(crossinline block: A.() -> Int, noinline other: A.() -> Int = { block.invoke() }) = A().other()

fun main() {
    println(inDefault({ 1 }))
}
