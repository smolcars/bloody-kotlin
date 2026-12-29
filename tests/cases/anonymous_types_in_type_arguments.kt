// CASE: are read as the supertype
class Inv<T>(var v: T)
class C {
    val a = Inv(object : CharSequence by "text" { override fun toString() = "own" })
    val b = mutableListOf(object : Runnable { override fun run() = println("ran") })
    val c = listOf(Inv(object { override fun toString() = "in a list" }))
    val d get() = arrayOf(object { override fun toString() = "in an array" })
    fun e() = mapOf(1 to object { override fun toString() = "in a map" })
    val f by lazy { Inv(object { override fun toString() = "lazy" }) }
}
fun runAll(all: MutableList<out Runnable>) { for (r in all) r.run() }
fun main() {
    val c = C()
    val a: CharSequence = c.a.v
    println("${a.length} $a")
    runAll(c.b)
    c.b.clear()
    println(c.b.size)
    val first: Inv<out Any> = c.c[0]
    println("${first.v} ${c.d[0]} ${c.e()[1]} ${c.f.v}")
}
// CASE: keep a class without supertypes where it can be null
class Inv<T>(var v: T) { fun set(x: T) { v = x } }
fun <T> maybe(x: T): Inv<T?> = Inv(x)
class C {
    val a = maybe(object { val own = "own" })
    val b = arrayOf(null, object { val own = "in an array" })
}
fun main() {
    val c = C()
    println(c.a.v?.own)
    c.a.set(null)
    println(c.a.v?.own)
    println(c.b[1]?.own)
    c.b[1] = null
    println(c.b.contentToString())
}
// CASE: of a private declaration keep the class
class Inv<T>(var v: T) { fun set(x: T) { v = x } }
class C {
    private val a = Inv(object { var own = 1 })
    fun f(): Int {
        val before = a.v
        before.own += 1
        a.set(before)
        return a.v.own
    }
}
fun main() = println(C().f())
// CASE: of a library are read as Any
// FILE: lib/L.kt
class Inv<T>(var v: T) { fun set(x: T) { v = x } }
class In<in T>(first: T) { val show = first.toString(); fun put(x: T) = "$show $x" }
fun <T> maybe(x: T): Inv<T?> = Inv(x)
fun <T> giving(x: T): (T) -> String = { "$x $it" }
class L {
    val a = maybe(object { })
    val b = In(object : Runnable { override fun run() {}; override fun toString() = "b" })
    val c = giving(object { override fun toString() = "c" })
    val d = Inv(object { override fun toString() = "d" })
}
// FILE: Main.kt
fun main() {
    val l = L()
    l.a.set("other")
    println(l.a.v)
    println(l.b.put(1))
    println(l.c("x"))
    println(l.d.v)
}
