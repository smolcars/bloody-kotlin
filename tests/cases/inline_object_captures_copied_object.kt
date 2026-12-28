import kotlin.coroutines.*
interface R { fun go(n: Int): Int }
inline fun chain(crossinline b: (Int) -> Int): R {
    val o = object { val k = 2; fun m(c: Int) = c + b(k); inline fun i(c: (Int) -> Int) = c(1) + b(k) }
    val p = object { fun q(n: Int) = o.m(n) * 2 }
    val u = object { fun q(n: Int) = n }
    return object : R { override fun go(n: Int) = p.q(n) + u.q(n) }
}
inline fun nests(crossinline b: (Int) -> Int): R {
    val o = object { val k = 2; fun m(c: Int) = c + b(k) }
    return object : R { override fun go(n: Int): Int { val z = object : R { override fun go(n: Int) = o.m(n) + 1 }; return z.go(n) } }
}
inline fun fromObject(crossinline b: (Int) -> Int): R {
    val o = object { val k = 2; fun m(c: Int) = c + b(k) }
    return object : R { override fun go(n: Int) = o.m(n) }
}
interface S { fun go(): Int }
inline fun twoClasses(flag: Boolean, crossinline b: () -> Int): S {
    val o = object : S { override fun go() = b() }
    if (flag) return object : S { override fun go(): Int { val z = object { fun run() = o.go() }; return z.run() } }
    return o
}
inline fun localFun(flag: Boolean, crossinline b: () -> Int): S {
    val o = object : S { override fun go() = b() }
    val p = object : S {
        override fun go(): Int {
            fun run() = o.go()
            return run()
        }
    }
    return if (flag) p else o
}
inline fun suspending(flag: Boolean, crossinline b: () -> Int): S {
    val o = object : S { override fun go() = b() }
    if (flag) return object : S {
        val n = 3
        override fun go(): Int { var r = 0; val f: suspend () -> Unit = { r = o.go() + n }; f.startCoroutine(Continuation(EmptyCoroutineContext) {}); return r }
    }
    return o
}
// Each call has classes of its own.
fun show(x: S, y: S) = println("${x.javaClass == y.javaClass} ${x.go()} ${y.go()}")
fun main() {
    for (flag in listOf(false, true)) {
        show(twoClasses(flag) { 1 }, twoClasses(flag) { 2 })
        show(localFun(flag) { 1 }, localFun(flag) { 2 })
        show(suspending(flag) { 1 }, suspending(flag) { 2 })
    }
    println(chain { it + 100 }.go(7)); println(chain { it + 200 }.go(7))
    println(fromObject { it + 100 }.go(7)); println(nests { it + 100 }.go(7))
}
