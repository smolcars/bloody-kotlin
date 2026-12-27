// FILE: lib/Builder.kt
package lib

class Block(val text: String)

class Builder {
    fun call(args: List<Block>) = "list"
    fun call(args: Iterable<Block>) = "iterable"
    fun call(vararg args: String) = "strings ${args.size}"
    fun call(vararg args: Block = emptyArray()) = "blocks ${args.size}"
    fun other(vararg args: Block = arrayOf(Block("a"))) = "blocks ${args.size}"
    fun other(vararg args: String) = "strings ${args.size}"
    fun chars(vararg args: CharSequence) = "chars ${args.size}"
    fun chars(vararg args: String = arrayOf("a")) = "strings ${args.size}"
}
// FILE: Main.kt
import lib.Block
import lib.Builder

fun local(vararg args: Int) = "ints"
fun local(vararg args: String = emptyArray()) = "strings"

fun main() {
    println(Builder().call())
    println(Builder().call("a"))
    println(Builder().call(Block("a")))
    println(Builder().other())
    println(Builder().chars())
    println(local())
}
