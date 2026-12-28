// The lambda of an inline function, invoked in a lambda or object of that function's lambda, which another inline function copies.
inline fun ping(crossinline p: (Int) -> Int): (Int) -> Int = { p(it) * 2 }
inline fun pong(crossinline q: (Int) -> Int): (Int) -> Int = { q(it) - 1 }
inline fun viaBoth(crossinline r: (Int) -> Int): (Int) -> Int = ping { a -> pong { b -> r(a + b) }(a) }
inline fun viaTwo(crossinline r: (Int) -> Int): (Int) -> Int = { a -> pong { b -> r(a + b) }(a) }
inline fun forward(crossinline r: (Int) -> Int): (Int) -> Int = { a -> pong(r)(a) }
inline fun viaThree(crossinline r: (Int) -> Int): (Int) -> Int = { a -> viaTwo { b -> r(a * b) }(a) }
inline fun viaObject(crossinline r: (Int) -> Int): (Int) -> Int = { a -> object { fun go() = pong { b -> r(a + b) }(a) }.go() }
inline fun viaSam(crossinline r: (Int) -> Int): () -> Unit { val x = Runnable { println(pong { b -> r(b) + 1 }(7)) }; return { x.run() } }
class Box(val n: Int) { fun use(m: Int) = viaTwo { x -> x * n + m }(m) + viaBoth { x -> viaTwo { y -> x + y * n }(x) }(m) }
fun main() {
    println(viaTwo { x -> x + 1 }(3))
    println(viaBoth { x -> x + 1 }(3))
    println(viaBoth { x -> viaBoth { y -> x * y }(x) }(3))
    println(viaTwo { x -> viaTwo { y -> x * y }(x) }(3))
    val k = 5; var s = 0
    println(viaTwo { x -> s += x; x + k }(3)); println(s)
    println(forward { x -> x * k }(3))
    println(viaThree { x -> x - k }(3))
    println(viaThree { x -> viaThree { y -> x + y + k }(x) }(3))
    println(viaObject { x -> x * k + s }(3))
    viaSam { x -> x * k + s }()
    println(Box(4).use(3))
    val f: (Int) -> Int = { it * 7 }
    println(viaTwo(f)(3)); println(viaBoth(f)(3)); println(viaThree(f)(2))
}
