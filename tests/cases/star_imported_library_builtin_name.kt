// CASE: star-imported library function with built-in name falls back when built-in does not apply
// FILE: lib/Lib.kt
package p

fun List(name: kotlin.String): kotlin.String = "lib.List($name)"
fun <T> List(size: Int, init: (Int) -> T): kotlin.String = "lib.List($size)"

// FILE: Main.kt
import p.*

fun main() {
    println(List("hello"))
    println(List(2) { it })
}

// CASE: same-package library functions come before built-in functions and Any constructor
// FILE: lib/Lib.kt
package app

fun Any(): kotlin.String = "app.Any"
fun Char(code: Int): kotlin.String = "app.Char($code)"
fun <T> List(size: Int, init: (Int) -> T): kotlin.String = "app.List($size)"
fun <T> MutableList(size: Int, init: (Int) -> T): kotlin.String = "app.MutableList($size)"

// FILE: Main.kt
package app

fun main() {
    println(Any())
    println(Char(65))
    println(List(2) { it })
    println(MutableList(2) { it })
}

// CASE: same-package library overload falls back to star-imported library overload with lambda argument
// FILE: lib/App.kt
package app

fun choose(x: Int) = "own"
fun String.choose(x: Int) = "extOwn"

// FILE: lib/Other.kt
package other

fun choose(x: String) = "star"
fun String.choose(x: String) = "extStar"

// FILE: Main.kt
package app
import other.*

fun main() {
    println(choose(run { "hi" }))
    println("a".choose(run { "hi" }))
}
