// CASE: ignored write
open class Base {
    open var d: Int
        get() = 5
        set(value) {}
}

class Child : Base() {
    override var d = 9
    fun increment() = ++super.d
}

fun main() {
    println(Child().increment())
}

// CASE: accessor order
open class Base {
    open var d = 5
        get() { println("base get $field"); return field }
        set(value) { println("base set $value"); field = value * 2 }
}

class Child : Base() {
    override var d = 9
        get() { println("override get $field"); return field }
        set(value) { println("override set $value"); field = value * 3 }

    fun run() {
        println(++super.d)
        println(super.d--)
        --super.d
        super.d++
        println(++this.d)
    }
}

fun receiver(): Base {
    println("receiver")
    return Child()
}

fun main() {
    Child().run()
    println(++receiver().d)
    println(receiver().d--)
}

// CASE: qualified receivers
interface Wide {
    var n: Long
        get() = 5L
        set(value) { println("wide set $value") }
}

open class Base {
    open var n: Long = 9L
    var small: Short
        get() = 5
        set(value) { println("small set $value") }
}

class Child : Base(), Wide {
    override var n = 11L
    fun increment() = ++super<Wide>.n
    val decrement = { --super.small }
    inner class Inner {
        fun increment() = ++super@Child.small
    }
}

fun main() {
    val child = Child()
    println(child.increment())
    println(child.decrement())
    println(child.Inner().increment())
    println(child.n)
}
