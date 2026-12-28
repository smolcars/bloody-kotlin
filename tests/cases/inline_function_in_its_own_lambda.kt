// FILE: lib/Lib.kt
package lib

inline fun one(n: Int, crossinline block: (Int) -> Int): () -> Int = { val m = block(n); m + n }
// FILE: Main.kt
package app

import lib.one

// The lambda of an inline function calls the same function again: each copy has its own lambdas and captures.
inline fun mine(crossinline block: (Int) -> Int) = one(1) { block(it) + block(1) }
inline fun lambda(crossinline block: (Int) -> Int): (Int) -> Int = { block(it) + block(1) }
inline fun obj(crossinline block: (Int) -> Int): () -> Int = object : () -> Int { val twice = block(2); override fun invoke() = block(5) + twice }
inline fun two(crossinline a: (Int) -> Int, crossinline b: (Int) -> Int): (Int) -> Int = { a(it) * b(it) }
inline fun deeper(crossinline block: (Int) -> Int): () -> () -> Int = { { block(3) + { block(4) }() } }
inline fun outer(crossinline block: (Int) -> Int): (Int) -> Int = lambda { v -> lambda { block(it) + v }(v) }
class Holder(val n: Int) { fun use(m: Int) = lambda { x -> lambda { y -> x * y + n + m }(x) + n }(m) }

fun main() {
    println(mine { x -> mine { y -> x + y }() }())
    println(lambda { x -> lambda { y -> x + y }(x) }(3))
    println(lambda { x -> lambda { y -> lambda { z -> x * 100 + y * 10 + z }(y) + x }(x) }(3))
    println(obj { x -> obj { x * 2 }() + obj { y -> obj { x + 7 + y }() }() }())
    println(two({ x -> two({ it + x }, { it - x })(9) }, { z -> two({ z }, { it * z })(2) })(4))
    val f: (Int) -> Int = { it * 5 }
    println(lambda { x -> lambda(f)(x) + x }(2)); println(two({ x -> two(f, { it + x })(x) }, f)(2)); println(two(f, { x -> two({ it - x }, f)(x + 1) })(2))
    println(deeper { x -> val w = x * 2L; deeper { y -> (x + y + w).toInt() }()() }()())
    println(outer { x -> outer { y -> x - 2 * y }(x) }(6)); println(Holder(4).use(3))
    var sum = 0
    println(lambda { x -> sum += x; lambda { y -> sum += y * x; sum }(x) }(2)); println(sum)
}
