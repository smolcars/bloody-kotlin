// The return type of a setter can be written as any name of Unit.
typealias Nothing2 = Unit
class C {
    var a = 1
        set(v): kotlin.Unit { field = v + 1 }
    var b = 1
        set(v): Nothing2 { field = v + 2 }
}
var c = 1
    set(value): Unit { field = value + 3 }
var Int.d: Int
    get() = this
    set(value): Nothing2 = println(this + value)

// The class that uses `Computed` first has another Unit.
class Other {
    class Unit
    fun get() = Computed().x
}
class Computed {
    var x get() = 5
        set(value): Unit { println(value) }
}

fun main() {
    val x = C()
    x.a = 1
    x.b = 1
    c = 1
    println("${x.a} ${x.b} $c")
    5.d = 6
    Computed().x = Other().get()
}
