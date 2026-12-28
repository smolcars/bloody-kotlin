// FILE: Main.kt
// A class or typealias that the code can't see, or a class deprecated with the level `HIDDEN`, hides nothing: the name means the next
// one further out, or the built-in type.
package names

import names.other.*

class kotlin {
    private class Unit
    private typealias Int = String
    protected class Long
}
var a = 1
    set(v): kotlin.Unit { field = v }
val b: kotlin.Int = 2
val c: kotlin.Long = 3000000000
val d: Double = 4.5
var e = 5
    set(v): Unit { field = v }

open class Base {
    private class Unit
    private class Int
    private class Byte
    private class Named
    private class Short
    private typealias Boolean = String
}
class Named { override fun toString() = "the package's class" }
typealias Short = String
class Derived : Base() {
    var x = 6
        set(v): Unit { field = v }
    val y: Int = 7
    val z = Byte.MAX_VALUE
    val named: Named = Named()
    val short: Short = "the package's alias"
    val yes: Boolean = true
}

open class First { class Char(val text: String) }
open class Second : First() { private class Char }
class Third : Second() { fun text(c: Char) = c.text }

class Deprecations {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    class Unit
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    class Int
    var x = 8
        set(v): Unit { field = v }
    val y: Int = 9
}

class Outer {
    class Long(val text: String)
    open class Hiding { private class Long }
    class Inner : Hiding() { val l: Long = Long("the outer class's") }
}

fun main() {
    a = 10
    e = 50
    val derived = Derived()
    derived.x = 60
    println("$a $b $c $d $e")
    println("${derived.x} ${derived.y} ${derived.z} ${derived.named} ${derived.short} ${derived.yes}")
    val deprecations = Deprecations()
    deprecations.x = 80
    println("${deprecations.x} ${deprecations.y}")
    println(Third().text(First.Char("the first class's")))
    println(Outer.Inner().l.text)
}
// FILE: Hidden.kt
package names

private class Double
private typealias Unit = String
// FILE: Other.kt
package names.other

typealias Unit = String
typealias Double = String
