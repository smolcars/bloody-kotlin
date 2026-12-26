// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver
fun length(f: Failure?): Int {
    if (f?.code != null) return f.code.text!!.length + f.code.text.length
    return -1
}

fun main() = println(listOf(length(null), length(Failure(null)), length(Failure(Code("ab")))))
// FILE: lib/Lib.kt
class Code(@JvmField val text: String?)
class Failure(@JvmField val code: Code?)
