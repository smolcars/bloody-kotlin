// FILE: Raw.java
public class Raw {
    public static class A extends java.util.ArrayList {}
    public static class B extends java.util.ArrayList {}
}
// FILE: Main.kt
// The supertypes that the branches share have a function type with a receiver or no type
// arguments, which the inference has no word for.
interface A : List<Int.() -> String>
interface B : List<Int.() -> String>
class Ones(val all: List<Int.() -> String>) : A, List<Int.() -> String> by all
class Twos(val all: List<Int.() -> String>) : B, List<Int.() -> String> by all

fun supertype(c: Boolean, a: A, b: B): String {
    val x = if (c) a else b
    return with(1) { x[0]() }
}

fun <X : List<Int.() -> String>, Y : List<Int.() -> String>> bound(c: Boolean, a: X, b: Y): String {
    val x = if (c) a else b
    return with(1) { x[0]() }
}

fun raw(c: Boolean, a: Raw.A, b: Raw.B): Int {
    val x = if (c) a else b
    x.add("hi")
    return x.size
}

fun main() {
    val a = Ones(listOf({ "a$this" }))
    val b = Twos(listOf({ "b$this" }))
    println(supertype(true, a, b) + supertype(false, a, b) + bound(true, a, b) + bound(false, a, b))
    println(raw(true, Raw.A(), Raw.B()))
}
