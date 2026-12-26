// The bridge of a property's accessor takes its context parameters too.
// FILE: lib/Library.kt
package lib

interface Source<T> { context(s: String) val x: T; context(s: String) var y: T }
open class LibraryBase {
    private var kept = "k"
    context(s: String) val x: String get() = "library $s"
    context(s: String) var y: String
        get() = kept + s
        set(value) { kept = value + s }
}
// FILE: Main.kt
import lib.*

class Own : Source<String> {
    private var kept = "k"
    context(s: String) override val x: String get() = "own $s"
    context(s: String) override var y: String
        get() = kept + s
        set(value) { kept = value + s }
}

open class Base<A> {
    var kept: Any? = null
    context(s: String) val x: Int get() = s.length
    context(s: String) var y: Int
        get() = s.length + (kept as Int? ?: 0)
        set(value) { kept = value }
    context(a: A) val z: String get() = "z $a"
}

interface Other<T, C> { context(c: C) val z: T }
class Inherited : Base<Long>(), Source<Int>, Other<String, Long>
class FromLibrary : LibraryBase(), Source<String>

fun <T> show(source: Source<T>, value: T) {
    with("ctx") {
        source.y = value
        println("${source.x} ${source.y}")
    }
}

fun main() {
    show(Own(), "v")
    show(Inherited(), 4)
    show(FromLibrary(), "v")
    val other: Other<String, Long> = Inherited()
    with(5L) { println(other.z) }
}
