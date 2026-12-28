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
// What a local function declares is copied with the object too.
inline fun reference(flag: Boolean, crossinline b: () -> Int): S {
    val o = object : S { override fun go() = b() }
    if (flag) return object : S {
        override fun go(): Int {
            fun read(n: Int = { o.go() }()): Int {
                val f = o::go
                return f() + n
            }
            return read()
        }
    }
    return o
}
inline fun serializable(flag: Boolean, crossinline b: () -> Int): S {
    val o = object : S { override fun go() = b() }
    if (flag) return object : S {
        override fun go(): Int {
            fun read(): Int {
                val f = @kotlin.jvm.JvmSerializableLambda { 42 }
                return if (f.javaClass.enclosingClass == this.javaClass) o.go() else -1
            }
            return read()
        }
    }
    return o
}
var saved: Continuation<Int>? = null
suspend fun hold(): Int = suspendCoroutine { saved = it }
inline fun resuming(flag: Boolean, crossinline b: () -> Int): S {
    val o = object : S { override fun go() = b() }
    if (flag) return object : S {
        override fun go(): Int {
            suspend fun read(n: Int): Int {
                suspend fun inner() = hold() + o.go()
                return inner() + n
            }
            var r = 0
            val f: suspend () -> Unit = { r = read(1000) }
            f.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
            saved!!.resume(1)
            return r
        }
    }
    return o
}
// An inline member without a lambda of its own, or with a function value for it.
inline fun member(crossinline b: (Int) -> Int): R {
    val o = object { fun m(c: Int) = c + b(1) }
    return object : R {
        inline fun plain(): Int { val z = object : R { override fun go(n: Int) = o.m(n) }; return z.go(3) }
        inline fun passed(crossinline c: (Int) -> Int): Int { val z = object : R { override fun go(n: Int) = o.m(c(n)) }; return z.go(3) }
        override fun go(n: Int) = plain() * 1000 + passed(double)
    }
}
// A member's default values are the copy's too.
inline fun defaults(flag: Boolean, crossinline b: () -> Int): S {
    val o = object : S { override fun go() = b() }
    if (flag) return object : S {
        fun value() = 10
        fun read(v: () -> Int = this::value, w: S = object : S { override fun go() = o.go() + value() }): Int = v() * w.go()
        fun own(v: () -> Int = @kotlin.jvm.JvmSerializableLambda { value() }) = if (v.javaClass.enclosingClass == this.javaClass) v() else -1
        override fun go() = read() + own() + o.go()
    }
    return o
}
// But a reference that needs nothing of the copy is the original's object.
interface References { fun direct(): Any; fun local(): Any; fun default(): Any }
inline fun <reified T> references() = object : References {
    fun type() = T::class
    override fun direct(): Any = ::hold
    override fun local(): Any { fun read(v: () -> Int = ::answer): Any = listOf(v, ::answer)
        return read() }
    override fun default(): Any { fun read(v: () -> Int = ::answer): Any = v
        return read() }
}
fun answer() = 42
fun same() { val (x, y) = listOf(references<Int>(), references<String>()); println("${x.direct() === y.direct()} ${x.local() == y.local()} ${x.default() === y.default()}") }
val double: (Int) -> Int = { it * 2 }
fun original(b: () -> Int) = "${reference(true, b).go()} ${serializable(true, b).go()} ${resuming(true, b).go()} ${defaults(true, b).go()}"
// Each call has classes of its own.
fun show(x: S, y: S) = println("${x.javaClass == y.javaClass} ${x.go()} ${y.go()}")
fun main() {
    for (flag in listOf(false, true)) {
        show(twoClasses(flag) { 1 }, twoClasses(flag) { 2 })
        show(localFun(flag) { 1 }, localFun(flag) { 2 })
        show(suspending(flag) { 1 }, suspending(flag) { 2 })
        show(reference(flag) { 1 }, reference(flag) { 2 })
        show(resuming(flag) { 1 }, resuming(flag) { 2 })
        show(defaults(flag) { 1 }, defaults(flag) { 2 })
    }
    println(original { 123 })
    same()
    println(member { it + 100 }.go(7)); println(member { it + 200 }.go(7))
    println(chain { it + 100 }.go(7)); println(chain { it + 200 }.go(7))
    println(fromObject { it + 100 }.go(7)); println(nests { it + 100 }.go(7))
}
