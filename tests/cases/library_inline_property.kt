// FILE: lib/Lib.kt
package lib

interface Shape { fun area(): Int }

class Host(val n: Int) {
    inline val next: () -> Int get() = { n + 1 }
    val shape: Shape inline get() = object : Shape { override fun area() = n * 2 }
}

inline val top: () -> String get() = { "top" }

// A module that copies these creates objects of the classes of their lambdas.
inline val String.loud: () -> String get() = { this + "!" }
val String.asking: () -> String inline get() = { this + "?" }
inline val String.shape: Shape get() = object : Shape { override fun area() = length }
inline val String.byLength: Comparator<String> get() = Comparator { a, b -> a.length - b.length + length }
inline val String.size: Int get() = try { length } finally { println("finally") }
inline var StringBuilder.end: () -> String
    get() = { takeLast(1).toString() }
    set(value) { append(value()) }
// FILE: Main.kt
package app

import lib.*

fun main() {
    println(Host(3).next())
    println(Host(3).shape.area())
    println(top())
    println("a".loud())
    println("a".asking())
    println("abc".shape.area())
    println("abc".byLength.compare("a", "bb"))
    println("abc".size)
    val text = StringBuilder("x")
    text.end = { "yz" }
    println(text.end())
}
