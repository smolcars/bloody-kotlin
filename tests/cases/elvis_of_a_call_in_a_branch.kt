// A generic call beside an integer literal in an elvis that ends a branch, or whose right side is
// an if: the literals get the type that all the branches have together.

fun <T> maybe(x: T): T? = x
fun <T> id(x: T): T = x
fun <T> one(x: T): List<T> = listOf(x)

fun show(x: Any?) = println("${x?.javaClass?.simpleName} $x")

fun branches(on: Boolean, long: Long, none: Long?) {
    val a = if (on) maybe(-3) ?: -3 else long
    show(a)
    val b = if (on) maybe(-3) ?: -3 else none ?: 1
    show(b)
    val c = if (on) maybe(-3) ?: long else 1
    show(c)
    val d = if (on) long else maybe(-3) ?: -3
    show(d)
    val e = if (on) maybe(-3) ?: -3 else "a"
    show(e)
    val f = when {
        on -> none ?: maybe(4) ?: 5
        else -> 6
    }
    show(f)
    show((if (on) maybe(-3) ?: -3 else none ?: 1) + 9L)
    show((if (on) maybe(-3) ?: -3 else none ?: 1)..9L)
}

fun rightSide(yes: Boolean, none: Long?) {
    println(one(none ?: if (yes) 1.5 else id(1)).map { it.javaClass.simpleName })
    println(one(none ?: if (yes) "a" else id(id(1))).map { it.javaClass.simpleName })
    println(one(none ?: if (yes) id(2) else 1.5).map { it.javaClass.simpleName })
    show(id(none ?: if (yes) 1.5 else id(1)))
    println(one(none ?: id(1)).map { it.javaClass.simpleName })
}

fun main() {
    for (on in listOf(true, false)) {
        branches(on, 7, null)
        rightSide(on, null)
        rightSide(on, 7)
    }
}
