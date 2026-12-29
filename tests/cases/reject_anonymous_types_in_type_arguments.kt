// CASE: don't take other objects
// REJECT: type mismatch
class Inv<T>(var v: T) { fun set(x: T) { v = x } }
class C {
    val a = Inv(object { })
    val b = mutableListOf(object : Runnable { override fun run() {} }, null)
    val c = arrayOf(arrayOf(object { }))
    fun d() = mutableMapOf(1 to object { })
}
fun main() {
    val c = C()
    c.a.set(Any())
    c.b.add(Runnable { })
    c.b.add(null)
    c.c[0] = arrayOf(Any())
    c.d()[2] = Any()
    val e: Inv<Any> = c.a
    val f: MutableList<Runnable?> = c.b
}
// CASE: that keep the class don't take others
// REJECT: type mismatch
class Inv<T>(var v: T) { fun set(x: T) { v = x } }
class In<in T>(x: T) { fun put(x: T) {} }
fun <T> maybe(x: T): Inv<T?> = Inv(x)
fun <T> taking(x: T): (T) -> Unit = { }
class C {
    val a = maybe(object { })
    val b = In(object { })
    val c = taking(object { })
    private val o = object { }
    val d = In(o)
    val e = In(In(o))
}
fun main() {
    val c = C()
    c.a.set(Any())
    c.b.put(Any())
    c.c(Any())
    c.e.put(In(Any()))
    c.e.put(c.d)
}
// CASE: of a library have no members of the class
// REJECT: unresolved reference: own
// FILE: lib/L.kt
class Inv<T>(var v: T)
fun <T> maybe(x: T): Inv<T?> = Inv(x)
class L { val a = maybe(object { val own = 1 }) }
// FILE: Main.kt
fun main() {
    println(L().a.v?.own)
}
