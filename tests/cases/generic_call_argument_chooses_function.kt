// A generic call as an argument is inferred with the call, so it fits a
// member that needs other type arguments than it would have on its own.
import java.util.Objects

class Box<T>(val value: T)
fun <T> id(x: T): T = x
fun <T> two(a: T, b: T) = Box(a)
fun <T : Number> number(x: T) = Box(x)

class R {
    fun list(x: MutableList<Any>) = "member"
    fun long(x: Long) = "member"
    fun box(x: Box<Number>) = "member"
    fun into(x: Box<in Int>) = "member"
    fun map(x: Map<Any, Any>) = "member"
    fun array(x: Array<Any>) = "member"
    fun nested(x: Box<Box<Any>>) = "member"
    fun bytes(x: List<Byte>) = "member"
    operator fun get(x: MutableList<Any>) = "member"
    infix fun beside(x: MutableList<Any>) = "member"

    fun test(b: Boolean) {
        println(list(mutableListOf(1)) + " " + list(ArrayList()) + " " + list(mutableListOf<Int>()))
        println(list(if (b) mutableListOf(1) else mutableListOf("")) + " " + list(id(mutableListOf(1))))
        println(long(id(1)) + " " + long(maxOf(1, 2)) + " " + long(id("")))
        println(box(two(1, 2.0)) + " " + box(number(1)) + " " + box(two(1, "")))
        println(into(two(1, 2)) + " " + into(Box("")))
        println(map(mapOf(1 to "")) + " " + map(mapOf("" to null)))
        println(array(arrayOf("")) + " " + array(arrayOf<String>()))
        println(nested(Box(id(Box(1)))) + " " + nested(Box(1)))
        println(bytes(listOf(1, 2)) + " " + bytes(listOf(1000)))
    }

    // A Java <T> T f(T) returns the Number? it takes.
    fun num(x: Number) = "member"
    fun java(n: Number?, m: Number) = num(Objects.requireNonNullElse(n, n)) + " " + num(Objects.requireNonNullElse(m, m))
}

fun list(x: Any?) = "function"
fun long(x: Any?) = "function"
fun box(x: Any?) = "function"
fun into(x: Any?) = "function"
fun map(x: Any?) = "function"
fun array(x: Any?) = "function"
fun nested(x: Any?) = "function"
fun bytes(x: Any?) = "function"
fun num(x: Any?) = "function"

operator fun R.get(x: Any) = "extension"
infix fun R.beside(x: Any) = "extension"
fun R.list(x: Any) = "extension"

fun main() {
    val r = R()
    r.test(true)
    println(r.java(1, 2))
    println(r[mutableListOf(1)] + " " + (r beside mutableListOf(1)) + " " + r.list(mutableListOf(1)) + " " + r.list(1))
}
