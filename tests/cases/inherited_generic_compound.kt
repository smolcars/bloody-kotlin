open class Q<T>(var gen: T)
open class F<T>(@JvmField var field: T)
class Text : Q<String>("a") { fun go(): String { gen += "h"; gen += 1; run { gen += "r" }; return gen } }
class Num : Q<Int>(1) { fun go(): Int { gen += 2; gen++; println(gen++); println(--gen); gen *= 3; return gen } }
class Wide : Q<Long>(1) { fun go(): Long { gen += 2; gen++; println(gen--); println(++gen); return gen } }
class Items : Q<List<Int>>(listOf(1)) { fun go(): Int { gen += 2; gen = gen + 3; return gen.size } }
class Maybe : Q<Int?>(null) { fun go(): Int? { gen = 4; gen = gen?.plus(1); return gen } }
class Field : F<String>("f") { fun go(): String { field += "h"; return field } }
class Java : j.P<Int>(1) { fun go(): Int { field += 2; field++; return field } }
class Mid<U : Any>(u: U) : Q<U>(u) { fun go(u: U): U { gen = u; return gen } }
fun main() { println(Text().go()); println(Num().go()); println(Wide().go()); println(Items().go()); println(Maybe().go()); println(Field().go()); println(Java().go()); println(Mid("m").go("n")) }
// FILE: j/P.java
package j; public class P<T> { public T field; public P(T t) { field = t; } }
