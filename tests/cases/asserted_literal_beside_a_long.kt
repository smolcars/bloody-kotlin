// The 1 of 1!! stays open for a Long beside it, before an operator or an overload is chosen.
fun pick(x: Int) = "Int $x"
fun pick(x: Long) = "Long $x"

fun show(c: Boolean, l: Long, i: Int, b: Byte, d: Double, n: Long?) {
    println(l + (1!! ?: -(-2147483648)))
    println(l - (if (c) 1!! else l))
    println(i + (if (c) 1!! else -(-2147483648)))
    println(d * (if (c) 1!! else -(-2147483648)))
    println(l + (if (c) 1!! else b))
    println(d * (try { -(127) } catch (e: Exception) { -(-2147483648) })!!)
    println(i + (if (c) 1 else -(-2147483648))!!)
    println(l < (if (c) 1!! else l))
    println((l..(if (c) n else 1!!)!!).last)
    println((if (c) n else 1!!)!! in 1..l)
    println(l.plus(if (c) 1!! else l))
    println((i..(if (c) 1!! else l)).last)
    println((l until (if (c) 1!! else l)).last)
    println(pick(if (c) 1!! else l))
    println(pick(if (c) 1!! else i))
    var x = l
    x += if (c) (1 + 2)!! else -(-2147483648)
    println(x)
    val a = longArrayOf(1)
    a[0] += if (c) 1!! else l
    println(a[0])
}

fun main() {
    show(true, 5, 6, 7, 2.5, 3)
    show(false, 5, 6, 7, 2.5, 3)
}
