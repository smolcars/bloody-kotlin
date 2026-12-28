// FILE: lib/Lib.kt
package lib

// A copy of a library's inline member inside another copy of it has a receiver of its own.

inline fun later(crossinline block: (Int) -> Int): (Int) -> Int = { block(it) + 1 }

inline fun obj(crossinline block: (Int) -> Int): (Int) -> Int {
    val made = object {
        val seen = block(1)
        fun run(i: Int) = block(i) * 2 + seen
    }
    return { made.run(it) }
}

class A(val k: Int) {
    inline fun simple(crossinline b: (Int) -> Int): (Int) -> Int = later { b(it) + k }
    inline fun inObject(crossinline b: (Int) -> Int): (Int) -> Int = obj { b(it) + k }
    inline fun both(crossinline b: (Int) -> Int): (Int) -> Int = obj { later { z -> b(z) + k }(it) + k }
    inline operator fun invoke(crossinline b: (Int) -> Int): (Int) -> Int = later { b(it) * 10 + k }
    inline fun Int.ext(crossinline b: (Int) -> Int): (Int) -> Int = later { b(it) * this + k }
    inline fun twice(crossinline b: (Int) -> Int): (Int) -> Int = later { b(it) + k + simple { y -> y * k }(it) }
}

class G<T>(val v: T) {
    inline fun size(crossinline b: (T) -> Int): () -> Int {
        val f = later { b(v) * 10 + it }
        return { f(1) }
    }
}

// The copy of inner in the library has a field for x already.
inline fun inner(crossinline b: () -> Int): () -> Int = { b() + 1 }
inline fun outer(crossinline a: () -> Int): () -> Int {
    val x = 10
    return inner { a() + x }
}
// FILE: Main.kt
package app

import lib.*

fun show(name: String, f: () -> Any?) = println(name + " " + f())
class B(val k: Int) {
    fun simple() = A(100).simple { x -> A(200).simple { y -> x + y + k }(x) }(3)
    fun inObject() = A(100).inObject { x -> A(200).inObject { y -> x + y + k }(x) }(3)
    fun both() = A(100).both { x -> A(200).both { y -> x + y + k }(x) }(3)
    fun three() = A(1).both { x -> A(20).both { y -> A(300).both { z -> x + y * z + k }(y) }(x) }(3)
}

fun fields(): Int {
    val x = 20
    return outer { val y = x + 1; outer { x * y }() }()
}

fun main() {
    show("fields") { fields() }
    show("simple") { A(100).simple { x -> A(200).simple { y -> x + y }(x) }(3) }
    show("inObject") { A(100).inObject { x -> A(200).inObject { y -> x + y }(x) }(3) }
    show("both") { A(100).both { x -> A(200).both { y -> x + y }(x) }(3) }
    show("same receiver") { val a = A(7); a.both { x -> a.both { y -> x + y }(x) }(3) }
    show("operator") { A(100)() { x -> A(200)() { y -> x + y }(x) }(3) }
    show("extension") { with(A(5)) { 2.ext { x -> with(A(6)) { 3.ext { y -> x + y }(x) } }(3) } }
    show("twice") { A(100).twice { x -> A(200).twice { y -> x + y }(x) }(3) }
    show("generic") { G(2).size { i -> G("abc").size { s -> s.length + i }() }() }
    show("member simple") { B(5).simple() }
    show("member object") { B(5).inObject() }
    show("member both") { B(5).both() }
    show("three") { B(5).three() }
    show("mixed") { A(100).both { x -> A(200).simple { y -> A(300).inObject { z -> x + y + z }(y) }(x) }(3) }
}
