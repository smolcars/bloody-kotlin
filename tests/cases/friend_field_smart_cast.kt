// A test module sees that the field of the module it tests is final.
// LIBRARY: friend
fun length(f: Failure?): Int {
    if (f?.code != null) return f.code.text!!.length + f.code.text.length
    return -1
}

fun main() = println(listOf(length(null), length(Failure(null)), length(Failure(Code("ab")))))
// FILE: lib/Lib.kt
class Code(@JvmField val text: String?)
class Failure(@JvmField val code: Code?)
