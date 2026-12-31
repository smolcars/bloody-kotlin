// FILE: lib/Base.kt
package lib

interface Full<E> : Collection<E> {
    override fun contains(element: E): Boolean = true
}

open class Base : Collection<String> by listOf("a") {
    override fun contains(element: String): Boolean = false
}

// CASE: conflicting_implementations
// NAMES:
// FILE: Main.kt
class Sub : lib.Base(), lib.Full<String>

// CASE: explicit_override
// FILE: Main.kt
import lib.Base
import lib.Full

class Sub : Base(), Full<String> {
    override fun contains(element: String) = super<Base>.contains(element)
}

fun main() {
    val names: Collection<String> = Sub()
    println(names.contains("a"))
}

// CASE: without_jvm_defaults
// LIBRARY OPTIONS: -jvm-default=disable
// NAMES: -jvm-default=disable
// FILE: Main.kt
class Sub : lib.Base(), lib.Full<String>
