// An object expression or a lambda in an interface calls a method of its supertype through an accessor in the interface.
interface Based { fun name() = "N"; val size: Int get() = 4; fun omitted(a: Int = 3) = a }
interface Mid : Based { override fun name() = "M" }
interface Sup : Mid, Based { override fun name() = "S"
    fun go() = object { override fun toString() = super<Mid>@Sup.name() + super<Mid>@Sup.omitted(2) + super<Mid>@Sup.size }.toString()
    fun late() = { super<Mid>@Sup.name() }()
}
interface I : Based { private inline fun run(crossinline f: () -> Int) = object { fun go() = super@I.name() + f() }.go()
 fun test() = run { 2 } }
fun main() { println(object : Sup {}.go()); println(object : Sup {}.late()); println(object : I {}.test()) }
