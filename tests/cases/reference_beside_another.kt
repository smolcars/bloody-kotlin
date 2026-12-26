// A reference to one of several functions that is a branch of an if, a when
// or a try, or the right side of an elvis, names the one that takes the
// parameters of another branch's function type. The most specific one is
// named whatever the other branch is.

// FILE: Main.kt
import java.util.Locale

class A(val s: String) {
    fun m(i: Int) = "mi$i$s"
    fun m(l: Long) = "ml$l$s"
    fun two(l: Long) = "two$l$s"
    fun p(s: String) = "ps$s"
    fun p(b: Boolean) = "pb$b"
    fun q(b: Boolean) = "q$b"
}

class C {
    val how: String
    constructor(i: Int) { how = "i$i" }
    constructor(s: String) { how = "s$s" }
}

fun made(s: String) = C("made$s")
fun single(s: String) = "single$s"
fun one(s: String) = 1
fun dup(i: Int) = "dup int"
fun dup(s: String) = "dup $s"
fun over(a: Any) = "Any"
fun over(a: CharSequence) = "CharSequence"
fun String.plain() = "plain $this"
fun last(i: Int) = i > 1

fun number(kind: Char, s: String) = when (kind) {
    'F' -> String::toFloat
    'I' -> String::toInt
    'B' -> String::toBoolean
    else -> throw IllegalArgumentException()
}(s)

fun chain(i: Int) = if (i == 1) String::toFloat else if (i == 2) String::toInt else String::toInt

fun call(f: Any, vararg xs: Any) {
    for (x in xs) {
        try {
            println((f as (Any, Any) -> Any)(A("r"), x))
        } catch (e: ClassCastException) {
            println("doesn't take $x")
        }
    }
}

fun main() {
    println("${number('F', "1")} ${number('I', "2")} ${number('B', "true")}")
    for (i in 1..2) {
        println((if (last(i)) ::single else ::dup)("a"))
        println((if (last(i)) ::dup else ::single)("b"))
        println((when (i) { 1 -> ::dup; 2 -> ::dup; else -> ::single })("c"))
        println((try { if (last(i)) error("") else ::single } catch (e: IllegalStateException) { ::dup })("d"))
        println((if (last(i)) ::over else ::single)("e"))
        println((if (last(i)) ::C else ::made)("f").how)
        println((if (last(i)) A::p else A::q)(A("g"), true))
        println((if (last(i)) A("h")::q else A("i")::p)(false))
        println(chain(i)("3"))

        val length: ((String) -> Int)? = if (last(i)) null else { s -> s.length }
        println((length ?: ::dup)("123"))
        println((length ?: String::toInt)("123"))
        println((if (last(i)) length ?: ::one else String::toInt)("7"))

        val cased = "Up".let(if (last(i)) String::uppercase else String::lowercase)
        val numbers = listOf("1", "22").map(if (last(i)) String::toInt else ::one)
        val sorted = listOf("b", "A").sortedBy(if (last(i)) String::uppercase else String::plain)
        println("$cased $numbers $sorted")
        println(with("Im") { val f = if (last(i)) ::uppercase else ::plain; f() })
        println((if (last(i)) "Bo"::lowercase else "Bo"::plain)())
        val named = if (last(i)) ::dup else ::one
        println(named.name)
    }
    call(if (last(1)) A::two else A::m, 1, 1L)
    call(if (last(1)) A::q else A::p, "s", true)
}
