// A method of an object in an inline function calls a lambda that calls the function again: the
// second object's methods don't take over the first one's locals.

interface Op { fun op(x: Int): Int }
inline fun made(crossinline b: () -> Int): Op {
    return object : Op {
        val first = run { val one = b(); one + 1 }
        override fun op(x: Int): Int {
            val before = x * 2
            var sum = 0
            val called = b()
            for (i in 1..2) { val twice = i * b(); sum += twice + i }
            return listOf(before).map { seen -> val got = b(); seen * 100 + got }.sum() + before * 10 + called + sum + first + x
        }
    }
}
inline fun <T> Int.typed(value: T, crossinline b: () -> T): Op {
    return object : Op {
        var total = b().toString().length + value.toString().length
        override fun op(x: Int): Int { total += x; return run { val got = b().toString().length; total * 10 + got } }
    }
}

class Host(val k: Int) {
    fun nested(limit: Int, text: String): Int = k.typed(7L) {
        6.typed(limit) {
            if (k > 9) return@typed text.length
            text.length.typed("a$limit") { if (limit > k) return@typed "a$k"; "b" + text.length }.op(k)
        }.op(k).toLong()
    }.op(k)
}

fun main() {
    println(Host(6).nested(0, "z"))
    println(Host(10).nested(0, "z"))
    println(Host(6).nested(8, "z"))
    val a = 1; val c = 2; val d = 3
    println(made { 1 }.op(3))
    println(made { val x = 4L; made { a + c + d + x.toInt() }.op(5) + x.toInt() }.op(3))
    println(made { val s = "ab"; made { val t = "cde"; made { t.length + s.length }.op(7) }.op(5) + s.length }.op(3))
}
