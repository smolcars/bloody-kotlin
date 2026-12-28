package names

import names.Owner.Long

// Typealiases of a file, a class or an import that are named like a built-in type
// hide that type. A call goes past one whose type has no constructor for it.
class Text(val text: kotlin.String = "own") {
    override fun toString(): kotlin.String = text
    companion object { val MAX_VALUE = "largest text" }
}
class Code(val number: kotlin.Int) { override fun toString(): kotlin.String = "code $number" }

typealias String = Text
typealias Char = Code
typealias Int = Text
typealias Any = kotlin.Any
typealias Unit = kotlin.Unit
private typealias Boolean = () -> kotlin.Unit

class Owner {
    typealias Long = Text
    typealias Char = Text
    fun make(): Any = Char("nested")
}

open class Base { typealias Byte = Code }
class Derived : Base() { fun make(): Any = Byte(3) }

class Function {
    typealias String = () -> Unit
    fun make(): Any = String()
}

class Numbered {
    class String(val number: kotlin.Int)
    fun make(): Any = String()
}

fun interface Action { fun run() }
class Interface {
    typealias Char = Action
    fun make(): Any = Char(66)
    fun run() = Char { println("run") }.run()
}

fun nothing(): Unit = Unit

fun main() {
    println(String())
    println(String("given"))
    println(String(charArrayOf('p', 'a', 's', 't')))
    println(Char(65))
    println(Int.MAX_VALUE)
    println(Int())
    println(kotlin.Int.MAX_VALUE)
    println(Long("imported"))
    println(Owner().make())
    println(Derived().make())
    println(Function().make())
    println(Numbered().make())
    println(Interface().make())
    Interface().run()
    println(nothing())
    println(Any() == Any())
    val block: Boolean = { println("called") }
    block()
}
