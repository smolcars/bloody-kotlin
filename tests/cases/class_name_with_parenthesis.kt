// A class whose name has the characters that end the parameters in a method's descriptor.
class `A)J`(val v: Int)
class `B(I)V`(val a: `A)J`, val b: Long)

class Box(val a: `A)J`)
interface Next { fun next(a: `A)J`, b: Long): `A)J` }

private fun plus(a: `A)J`, b: Long): Long = a.v + b
fun twice(a: `A)J`, b: `B(I)V`): Int = a.v * 2 + b.a.v

fun use(a: `A)J`, flag: Boolean): Int {
    val box = if (flag) Box(a) else Box(`A)J`(7))
    return box.a.v
}

fun main() {
    val a = `A)J`(3)
    println(use(a, true))
    println(use(a, false))
    val next = object : Next { override fun next(a: `A)J`, b: Long): `A)J` = if (b > 2L) `A)J`(a.v + b.toInt()) else a }
    println(next.next(a, 5L).v)
    println(next.next(a, 1L) === a)
    println(plus(a, 4L))
    println(twice(a, `B(I)V`(a, 1L)))
}
