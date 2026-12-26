// The right side of an elvis that is an operand gives the call on its left its
// variables, before the call's lambda is checked.
fun <T : Any> none(f: (T) -> Unit): T? = null
fun <T : Any> count(f: (T) -> Int): T? = null

fun main() {
    val n = 3; val l = 5L; val d = 2.5; val c = 'b'; val s = "k"
    println((none { it.inc() } ?: 3)..5)
    println((none { it.inc() } ?: 3L)..<5L)
    println((none { it.inc() } ?: 9) downTo 7)
    println((none { it.inc() } ?: 'a')..c)
    println((none { it.length } ?: "a").."c")
    println(1..(none { it.inc() } ?: 3))
    println(1L..(count { it.toInt() } ?: 3L))
    println('a'..(none { it.inc() } ?: 'c'))
    println(n + (none { it.inc() } ?: 3)); println(l - (none { it.inc() } ?: 3)); println(d * (none { it.toInt() } ?: 2.0))
    println(n < (none { it.inc() } ?: 4)); println(s < (none { it.length } ?: "l")); println(n % (count { it.inc() } ?: 2))
    println((none { it.inc() } ?: 1) + (none { it.inc() } ?: 2))
    println((none { it.inc() } ?: 2) in 1..3); println(n in (none { it.inc() } ?: 1)..(none { it.inc() } ?: 2))
    println((none { it.length } ?: "f") as CharSequence)
    for (i in (none { it.inc() } ?: 1)..(none { it.inc() } ?: 3)) print(i)
    println()
    println(listOf(((none { it.inc() } ?: 1) + 1), n + (none { it.inc() } ?: 1)))
}
